const vm = require('node:vm');
const fs = require('node:fs');
const assert = require('node:assert/strict');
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
        getValues: () => Array.from({length: h}, (_, i) => data[r - 1 + i].slice(c - 1, c - 1 + w)),
        setValues(rows) { rows.forEach((row, i) => {
          const destination = data[r - 1 + i] ??= [];
          row.forEach((value, j) => destination[c - 1 + j] = value);
        }); },
        setValue(value) { data[r - 1][c - 1] = value; }
      };
    }
  };
}
const properties = new Map([['FULL_LOCK_ADMIN_PASSWORD', 'fixture-only']]);
const workbook = {getId: () => 'fixture', getUrl: () => 'fixture', getSheetByName: name => sheets[name] ? sheet(name) : null, insertSheet: sheet};
const runtime = vm.createContext({
  Date, console,
  SpreadsheetApp: {create: () => workbook, openById: () => workbook, flush() {}},
  LockService: {getScriptLock: () => ({waitLock() {}, releaseLock() {}})},
  PropertiesService: {getScriptProperties: () => ({getProperty: key => properties.get(key), setProperty: (key, value) => properties.set(key, value)})},
  ContentService: {MimeType: {JSON: 'JSON'}, createTextOutput: value => ({setMimeType: () => JSON.parse(value)})}
});
vm.runInContext(fs.readFileSync('control-center/apps-script/Code.gs', 'utf8'), runtime);
const post = request => runtime.doPost({postData: {contents: JSON.stringify(request)}});
const id = 'a'.repeat(64);
const checkin = () => post({type: 'checkin', deviceId: id, model: '=fixture', version: '1.0'});
const admin = (action, payload) => post({type: 'admin', password: 'fixture-only', action, payload});
assert.equal(checkin().allowed, true);
assert.equal(checkin().allowed, true);
assert.equal(admin('getState').state.devices.length, 1);
assert.equal(sheets.Devices[1][6], "'=fixture");
assert.equal(post({type: 'admin', password: 'wrong', action: 'getState'}).ok, false);
assert.equal(post({type: 'checkin', deviceId: 'bad'}).ok, false);
assert.equal(admin('setDeviceEnabled', {deviceId: id, enabled:false}).ok, true);
assert.deepEqual(checkin(), {ok:true, allowed:false, enabled:true});
assert.equal(admin('setGlobalEnabled', {enabled:false}).ok, true);
assert.equal(checkin().enabled, false);
assert.equal(admin('setGlobalEnabled', {enabled:true}).ok, true);
assert.equal(checkin().allowed, false);
assert.equal(admin('setDeviceEnabled', {deviceId:id, enabled:true}).ok, true);
assert.equal(checkin().allowed, true);
assert.equal(admin('getState').state.audit.length, 4);
console.log('15 control-center checks passed');
