package org.firstinspires.ftc.teamcode.framework;

public interface Subsystem {
    void init();
    default void loop() {}
}
