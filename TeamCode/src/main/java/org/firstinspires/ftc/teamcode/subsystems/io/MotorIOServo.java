package org.firstinspires.ftc.teamcode.subsystems.io;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.seattlesolvers.solverslib.hardware.servos.ServoEx;

import org.firstinspires.ftc.teamcode.config.Constants.ServoIOConstants;

public class MotorIOServo implements MotorIO {
  private final double kMaximumDegrees;
  private final ServoEx servo;

  private double targetDegrees = -1;

  public MotorIOServo(HardwareMap hardwareMap, String kServoIdentifier, double maximumDegrees) {
    servo = new ServoEx(hardwareMap, kServoIdentifier);
    kMaximumDegrees = maximumDegrees;
  }

  @Override
  public void updateInputs(MotorIOInputsAutoLogged inputs) {
    inputs.targetVelocity = -1;
    inputs.rpm = -1;
    inputs.targetDegrees = targetDegrees;
    inputs.position = servo.get();
    inputs.degrees = servo.get() * kMaximumDegrees;
  }

  // TODO:
  // * Refactor to use a PID to set voltage control of servos
  @Override
  public void setTargetAngle(double degrees) {
    double clampedDegrees = Math.max(0, Math.min(degrees, kMaximumDegrees));
    targetDegrees = clampedDegrees;

    // Scale our designated degrees to our maximum.
    double position = (clampedDegrees / kMaximumDegrees);
    servo.set(position);
  }
}
