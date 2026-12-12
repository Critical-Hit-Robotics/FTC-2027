package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;

import org.firstinspires.ftc.teamcode.subsystems.ControlHub.ControlHubSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.vision.VisionSubsystem;

public class Robot {
  public final ElapsedTime runtime = new ElapsedTime();
  public final Drivetrain drive;
  public final IntakeSubsystem intake;
  public final ShooterSubsystem shooter;
  public final TurretSubsystem turret;
  public final ControlHubSubsystem controlHub;
  public final VisionSubsystem vision;

  public final GamepadEx driverController;

  public Robot(HardwareMap hardwareMap, Gamepad gamepad1) {
    driverController = new GamepadEx(gamepad1);

    controlHub = new ControlHubSubsystem(hardwareMap);
    drive = new Drivetrain(hardwareMap, driverController);
    intake = new IntakeSubsystem(hardwareMap, controlHub.getVoltageSupplier());
    shooter = new ShooterSubsystem(hardwareMap, controlHub.getVoltageSupplier());
    turret = new TurretSubsystem(hardwareMap, controlHub.getVoltageSupplier());
    vision = new VisionSubsystem(hardwareMap, drive, shooter, turret);
  }
}
