package org.firstinspires.ftc.teamcode.framework;

import com.youfuns.webserver.WebServer;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class FtcWebServer {
    public static WebServer<?, ?, ?> server;
    public static int initServer(int initialPort, FtcOpMode opMode) {
        int port = initialPort;
        while (server == null) {
            try {
                server = WebServer.create(port);
            } catch (Exception e) {
                port++;
            }
        }
        opMode.telemetry.addLine("Port: " + port);
        opMode.telemetry.update();
        opMode.sleep(500);
        return port;
    }
}
