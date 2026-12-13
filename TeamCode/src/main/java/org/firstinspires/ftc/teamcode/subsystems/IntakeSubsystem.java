package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.Subsystem;

import org.firstinspires.ftc.teamcode.config.Constants.IntakeConstants;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIO;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOGoBuilda;
import org.firstinspires.ftc.teamcode.subsystems.io.MotorIOInputsAutoLogged;
import org.firstinspires.ftc.teamcode.util.MotorMath;

import java.util.function.DoubleSupplier;

public class IntakeSubsystem implements Subsystem {

  private final MotorIO rollerMotorLeft;
  private final MotorIO rollerMotorRight;
  private final MotorIOInputsAutoLogged rollerMotorLeftInputs;
  private final MotorIOInputsAutoLogged rollerMotorRightInputs;
  final DoubleSupplier voltageSupplier;

  private static void applyIntakeRollerSettings(DcMotorEx motor) {
    motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
  }

  public IntakeSubsystem(HardwareMap hardwareMap, DoubleSupplier voltageSupplier) {
    this.voltageSupplier = voltageSupplier;

    rollerMotorLeft =
        new MotorIOGoBuilda(
            hardwareMap,
            IntakeConstants.rollerMotorLeftKey,
            voltageSupplier,
            IntakeSubsystem::applyIntakeRollerSettings);
    rollerMotorRight =
        new MotorIOGoBuilda(
            hardwareMap,
            IntakeConstants.rollerMotorRightKey,
            voltageSupplier,
            IntakeSubsystem::applyIntakeRollerSettings);

    rollerMotorRightInputs = new MotorIOInputsAutoLogged();
    rollerMotorLeftInputs = new MotorIOInputsAutoLogged();
  }

  @Override
  public void periodic() {
    rollerMotorLeft.updateInputs(rollerMotorLeftInputs);
    rollerMotorRight.updateInputs(rollerMotorRightInputs);
  }

  private void setRPM(double rpm) {
    rollerMotorLeft.setTargetVelocity(rpm);
    rollerMotorRight.setTargetVelocity(rpm);
  }

  public Command runIntake() {
    return runEnd(
        () -> {
          setRPM(IntakeConstants.kRollerTargetVelocity);
        },
        () -> {
          setRPM(0);
        });
  }
}
