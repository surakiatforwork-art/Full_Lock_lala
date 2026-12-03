const vm = require('node:vm');
const fs = require('node:fs');
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const sheets = {};
function sheet(name) {
  const data = sheets[name] ??= [];
  return {
    getLastRow: () => data.length,
    getLastColumn: () => data[0]?.length ?? 0,
    getDataRange: () => ({getValues: () => data.map(row => row.slice())}),
    appendRow: row => data.push(row),
    setFrozenRows() {},
    getRange(r, c, h, w) {
      return {
        setNumberFormat() {},
        getValues: () => Array.from({length: h ?? 1}, (_, i) => (data[r - 1 + i] ?? []).slice(c - 1, c - 1 + (w ?? 1))),
        setValues(rows) { rows.forEach((row, i) => {
          const destination = data[r - 1 + i] ??= [];
          row.forEach((value, j) => destination[c - 1 + j] = value);
        }); },
        setValue(value) { data[r - 1][c - 1] = value; }
      };
    }
  };
}
// Ephemeral test-only signing secret; never load production environment credentials.
const bridgeSecret = crypto.randomBytes(32).toString('hex');
const properties = new Map([['FULL_LOCK_BRIDGE_SECRET', bridgeSecret]]);
const cached = new Map();
const cache = {
  get(key) { const item = cached.get(key); return item && item.expires > Date.now() ? item.value : null; },
  put(key, value, ttl) { cached.set(key, {value, expires: Date.now() + ttl * 1000}); },
  remove(key) { cached.delete(key); }
};
const workbook = {getId: () => 'fixture', getUrl: () => 'fixture', getSheetByName: name => sheets[name] ? sheet(name) : null, insertSheet: sheet};
const runtime = vm.createContext({
  Date, console,
  SpreadsheetApp: {create: () => workbook, openById: () => workbook, flush() {}},
  LockService: {getScriptLock: () => ({tryLock: () => true, releaseLock() {}})},
  CacheService: {getScriptCache: () => cache},
  Utilities: {
    getUuid: () => crypto.randomUUID(),
    computeHmacSha256Signature: (text, secret) => [...crypto.createHmac('sha256', secret).update(text).digest()]
  },
  PropertiesService: {getScriptProperties: () => ({getProperty: key => properties.get(key), setProperty: (key, value) => properties.set(key, value)})},
  ContentService: {MimeType: {JSON: 'JSON'}, createTextOutput: value => ({setMimeType: () => JSON.parse(value)})}
});
vm.runInContext(fs.readFileSync('control-center/apps-script/Code.gs', 'utf8'), runtime);
runtime.setupDatabase();
const rawPost = envelope => runtime.doPost({postData: {contents: JSON.stringify(envelope)}});
const envelope = request => {
  const body = JSON.stringify(request), timestamp = Date.now(), nonce = crypto.randomBytes(16).toString('hex');
  const signature = crypto.createHmac('sha256', bridgeSecret).update(`${timestamp}.${nonce}.${body}`).digest('hex');
  return {timestamp, nonce, body, signature};
};
const post = request => rawPost(envelope(request));
const id = 'a'.repeat(64);
const access = type => post({action: 'access', payload: {type, deviceId: id, model: '=fixture', version: '1.0'}});
const checkin = () => access('checkin');
const actor = vm.runInContext('ADMIN_EMAILS[0]', runtime);
const admin = (action, payload) => post({actor, action, payload});
assert.equal(rawPost({type: 'checkin', deviceId: id}).status, 401);
const tampered = envelope({action: 'count'}); tampered.body = JSON.stringify({action: 'getState', actor});
assert.equal(rawPost(tampered).status, 401);
const expired = envelope({action: 'count'}); expired.timestamp -= 120000;
assert.equal(rawPost(expired).status, 401);
assert.equal(checkin().status, 401); // Unknown devices must explicitly register.
assert.equal(access('register').allowed, true);
assert.equal(checkin().allowed, true);
assert.equal(checkin().allowed, true);
assert.equal(admin('getState').state.devices.length, 1);
assert.equal(sheets.Devices[1][4], "'=fixture");
assert.equal(post({actor: 'unauthorized@example.invalid', action: 'getState'}).status, 403);
assert.equal(post({action: 'access', payload: {type: 'checkin', deviceId: 'bad'}}).ok, false);
assert.equal(admin('setDeviceEnabled', {deviceId: id, enabled:false}).ok, true);
assert.deepEqual(checkin(), {ok:true, allowed:false, enabled:true});
assert.equal(admin('setGlobalEnabled', {enabled:false}).ok, true);
assert.equal(checkin().enabled, false);
assert.equal(admin('setGlobalEnabled', {enabled:true}).ok, true);
assert.equal(checkin().allowed, false);
assert.equal(admin('setDeviceEnabled', {deviceId:id, enabled:true}).ok, true);
assert.equal(checkin().allowed, true);
assert.equal(admin('getState').state.audit.length, 4);
const retry = envelope({actor, action: 'setGlobalEnabled', payload: {enabled: true}});
const before = admin('getState').state.audit.length;
assert.deepEqual(rawPost(retry), rawPost(retry));
assert.equal(admin('getState').state.audit.length, before + 1);
console.log('Control-center checks passed: signed requests, rejected invalid/unsigned requests, registration, permissions, cache invalidation, audit, retry idempotency');
