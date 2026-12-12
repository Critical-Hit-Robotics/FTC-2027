package org.firstinspires.ftc.teamcode.subsystems.io.flywheel;

import Ori.Coval.Logging.AutoLog;

public interface FlywheelIO {
  @AutoLog
  public class FlyWheelIOInputs {
    public double position;
    public double degrees;

    public double targetVelocity;
    public double targetDegrees;
  }

  public void setAngle();

  public void getAngle();
}
