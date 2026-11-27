package br.com.rgasparin.superutils;

import javax.management.MBeanServerConnection;
import javax.management.ObjectName;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;

public class WebSphereManager {
    private MBeanServerConnection mbsc;

    public void connect(String host, int port, String user, String password) throws Exception {
        JMXServiceURL url = new JMXServiceURL(
                "service:jmx:soap://" + host + ":" + port + "/JMXConnector"
        );
        java.util.Map<String, Object> env = new java.util.HashMap<>();
        env.put(JMXConnector.CREDENTIALS, new String[]{user, password});
        JMXConnector jmxc = JMXConnectorFactory.connect(url, env);
        mbsc = jmxc.getMBeanServerConnection();
    }

    public void stopApp(String serverName, String appName) {
        try {
            System.out.println("Stopping Application " + appName + " on " + serverName + "...");
            ObjectName appMgr = new ObjectName("WebSphere:type=ApplicationManager,*");
            mbsc.invoke(appMgr, "stopApplication",
                    new Object[]{appName},
                    new String[]{"java.lang.String"});
            System.out.println("Application " + appName + " stopped on " + serverName + "!");
        } catch (Exception e) {
            System.out.println("Ignoring error - " + e.getMessage());
        }
    }

    public void startApp(String appName) throws Exception {
        ObjectName appMgr = new ObjectName("WebSphere:type=ApplicationManager,...");
        mbsc.invoke(appMgr, "startApplication", new Object[]{appName}, new String[]{"java.lang.String"});
    }

}
