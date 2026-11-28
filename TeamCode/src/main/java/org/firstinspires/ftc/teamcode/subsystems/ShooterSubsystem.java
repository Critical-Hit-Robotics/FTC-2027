package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Subsystem;

import org.firstinspires.ftc.teamcode.config.Constants.ShooterConstants;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIO;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOGoBuilda;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOInputsAutoLogged;

import java.util.function.DoubleSupplier;

public class ShooterSubsystem implements Subsystem {

  MotorIO frontFlyWheel;
  MotorIO backFlyWheel;

  MotorIOInputsAutoLogged backFlyWheelInputs;
  MotorIOInputsAutoLogged frontFlyWheelInputs;

  public ShooterSubsystem(HardwareMap hardwareMap, DoubleSupplier voltageSupplier) {
    frontFlyWheel =
        new MotorIOGoBuilda(hardwareMap, ShooterConstants.frontFlywheelKey, voltageSupplier);
    backFlyWheel =
        new MotorIOGoBuilda(hardwareMap, ShooterConstants.backFlywheelKey, voltageSupplier);
    frontFlyWheelInputs = new MotorIOInputsAutoLogged();
    backFlyWheelInputs = new MotorIOInputsAutoLogged();
  }

  // Seconds
  public double timeOfFlight(double distanceCM) {
    return 1.0;
  }

  public void setRPM(double rpm) {
    backFlyWheel.setTargetVelocity(rpm);
    frontFlyWheel.setTargetVelocity(rpm);
  }

  @Override
  public void periodic() {
    backFlyWheel.updateInputs(backFlyWheelInputs);
    frontFlyWheel.updateInputs(frontFlyWheelInputs);

    setRPM(ShooterConstants.targetRotationsPerMinute);
  }
}
