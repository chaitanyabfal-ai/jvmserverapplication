package com.middleware.monitoring.model;

public class AppInfo {

    private final String application;
    private final String version;
    private final String javaVersion;
    private final String javaVendor;
    private final String osName;
    private final String osArch;
    private final int availableProcessors;
    private final long uptimeMillis;

    public AppInfo(String application, String version, String javaVersion, String javaVendor,
                   String osName, String osArch, int availableProcessors, long uptimeMillis) {
        this.application = application;
        this.version = version;
        this.javaVersion = javaVersion;
        this.javaVendor = javaVendor;
        this.osName = osName;
        this.osArch = osArch;
        this.availableProcessors = availableProcessors;
        this.uptimeMillis = uptimeMillis;
    }

    public String getApplication() { return application; }
    public String getVersion() { return version; }
    public String getJavaVersion() { return javaVersion; }
    public String getJavaVendor() { return javaVendor; }
    public String getOsName() { return osName; }
    public String getOsArch() { return osArch; }
    public int getAvailableProcessors() { return availableProcessors; }
    public long getUptimeMillis() { return uptimeMillis; }
}
