package com.fulllock.app;

public class FullLockApp extends android.app.Application {
    @Override public void onCreate(){super.onCreate();AppIssues.install(this);RootMode.retireUnused(this);Profiles.initialize(this);if(Store.recoverInterruptedOpenings(this)&&RootMode.enabled(this))AppIssues.interrupted(this);RootSetup.updatePending=RootMode.enabled(this)&&RootSetup.needsUpgrade(this);RemoteAccess.start(this);if(!RemoteAccess.blocked()&&RootMode.enabled(this)&&!RootSetup.updatePending)LocalRelayClient.start(this);}
}
