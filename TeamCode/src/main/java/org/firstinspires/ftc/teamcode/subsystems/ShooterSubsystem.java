package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Subsystem;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.config.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIO;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOGoBuilda;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOInputsAutoLogged;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOServo;

import java.util.function.DoubleSupplier;

public class ShooterSubsystem implements Subsystem {

  private final MotorIO frontFlyWheel;
  private final MotorIO backFlyWheel;
  private final MotorIO hoodServo;

  private final MotorIOInputsAutoLogged backFlyWheelInputs;
  private final MotorIOInputsAutoLogged frontFlyWheelInputs;
  private final MotorIOInputsAutoLogged hoodServoInputs;

  public ShooterSubsystem(HardwareMap hardwareMap, DoubleSupplier voltageSupplier) {

    frontFlyWheel =
        new MotorIOGoBuilda(hardwareMap, ShooterConstants.frontFlywheelKey, voltageSupplier);
    backFlyWheel =
        new MotorIOGoBuilda(hardwareMap, ShooterConstants.backFlywheelKey, voltageSupplier);
    hoodServo =
        new MotorIOServo(
            hardwareMap, ShooterConstants.hoodServoKey, ShooterConstants.maxHoodRotation);

    frontFlyWheelInputs = new MotorIOInputsAutoLogged();
    backFlyWheelInputs = new MotorIOInputsAutoLogged();
    hoodServoInputs = new MotorIOInputsAutoLogged();
  }

  // Seconds
  public double timeOfFlight(double distanceCM) {
    return 1.0;
  }

  public void setRPM(double rpm) {
    backFlyWheel.setTargetVelocity(rpm);
    frontFlyWheel.setTargetVelocity(rpm);
  }

  public double getAngle(double distance, DistanceUnit unit) {
    double distanceCM = unit.toCm(distance);
    // Do something here

    return 1.0;
  }

  public void setAngle(double degrees) {
    // Todo: check angle
    hoodServo.setTargetAngle(degrees);
  }

  // TODO:
  // * shooter angle should constantly be updating to match our future pose

  @Override
  public void periodic() {
    backFlyWheel.updateInputs(backFlyWheelInputs);
    frontFlyWheel.updateInputs(frontFlyWheelInputs);
    hoodServo.updateInputs(hoodServoInputs);

    setRPM(ShooterConstants.targetRotationsPerMinute);
  }
}
