package org.firstinspires.ftc.teamcode;

import com.pedropathing.ivy.Scheduler;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import Ori.Coval.Logging.Logger.KoalaLog;

@TeleOp
public class MainOpMode extends OpMode {

  protected Robot robot;

  @Override
  public void init() {
    KoalaLog.setup(hardwareMap);
    robot = new Robot(hardwareMap, gamepad1);

    telemetry.addData("Status", "Initialized");
    telemetry.update();
  }

  @Override
  public void start() {
    Scheduler.reset();
    robot.runtime.reset();
    KoalaLog.start();
  }

  @Override
  public void loop() {
    robot
        .driverController
        .getGamepadButton(GamepadKeys.Button.RIGHT_BUMPER)
        .whenPressed(robot.intake.runIntake());
    robot
        .driverController
        .getGamepadButton(GamepadKeys.Button.A)
        .whenPressed(new InstantCommand(robot.drive::resetIMUYaw));

    telemetry.addData("Status", "Run Time: " + robot.runtime.toString());

    Scheduler.execute();
  }

  @Override
  public void stop() {
    KoalaLog.stop();
  }
}
