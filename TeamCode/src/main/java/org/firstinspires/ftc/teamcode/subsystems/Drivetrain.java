package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.command.Subsystem;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Velocity;
import org.firstinspires.ftc.teamcode.config.Constants;

public class Drivetrain implements Subsystem {
  private final DcMotorEx frontLeftDrive;
  private final DcMotorEx frontRightDrive;
  private final DcMotorEx backLeftDrive;
  private final DcMotorEx backRightDrive;
  private final GamepadEx controller;

  private final IMU imu;

  // TODO: Implement
  public Pose3D getRobotPose() {
    throw new UnsupportedOperationException("getRobotPose is not implemented");
  }

  public Velocity getRobotVelocity() {
    throw new UnsupportedOperationException("getRobotVelocity is not implemented");
  }

  public Drivetrain(HardwareMap hardwareMap, GamepadEx controller) {
    frontLeftDrive = hardwareMap.get(DcMotorEx.class, Constants.DriveConstants.frontLeftDriveKey);
    frontRightDrive = hardwareMap.get(DcMotorEx.class, Constants.DriveConstants.frontRightDriveKey);
    backLeftDrive = hardwareMap.get(DcMotorEx.class, Constants.DriveConstants.backLeftDriveKey);
    backRightDrive = hardwareMap.get(DcMotorEx.class, Constants.DriveConstants.backRightDriveKey);
    imu = hardwareMap.get(IMU.class, Constants.DriveConstants.IMUKey);

    this.controller = controller;

    frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
    backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
    frontRightDrive.setDirection(DcMotor.Direction.FORWARD);
    backRightDrive.setDirection(DcMotor.Direction.FORWARD);

    frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

    controller.getGamepadButton(GamepadKeys.Button.A).whenPressed(imu::resetYaw);
  }

  // Could be turned into a command
  @Override
  public void periodic() {

    if (controller.getGamepadButton(GamepadKeys.Button.LEFT_BUMPER).get()) {
      drive(-controller.getLeftY(), controller.getLeftX(), controller.getRightX());
    } else {
      driveFieldRelative(-controller.getLeftY(), controller.getLeftX(), controller.getRightX());
    }
  }

  // This routine drives the robot field relative
  private void driveFieldRelative(double forward, double right, double rotate) {
    // First, convert direction being asked to drive to polar coordinates
    double theta = Math.atan2(forward, right);
    double r = Math.hypot(right, forward);

    // Second, rotate angle by the angle the robot is pointing
    theta =
        AngleUnit.normalizeRadians(
            theta - imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));

    // Third, convert back to cartesian
    double newForward = r * Math.sin(theta);
    double newRight = r * Math.cos(theta);

    // Finally, call the drive method with robot relative forward and right amounts
    drive(newForward, newRight, rotate);
  }

  public void drive(double forward, double right, double rotate) {
    double frontLeftPower = forward + right + rotate;
    double frontRightPower = forward - right - rotate;
    double backRightPower = forward + right - rotate;
    double backLeftPower = forward - right + rotate;

    double maxPower = 1.0;
    double maxSpeed = 1.0; // make this slower for outreaches

    // This is needed to make sure we don't pass > 1.0 to any wheel
    // It allows us to keep all of the motors in proportion to what they should
    // be and not get clipped
    maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
    maxPower = Math.max(maxPower, Math.abs(frontRightPower));
    maxPower = Math.max(maxPower, Math.abs(backRightPower));
    maxPower = Math.max(maxPower, Math.abs(backLeftPower));

    // We multiply by maxSpeed so that it can be set lower for outreaches
    // When a young child is driving the robot, we may not want to allow full
    // speed.
    frontLeftDrive.setPower(maxSpeed * (frontLeftPower / maxPower));
    frontRightDrive.setPower(maxSpeed * (frontRightPower / maxPower));
    backLeftDrive.setPower(maxSpeed * (backLeftPower / maxPower));
    backRightDrive.setPower(maxSpeed * (backRightPower / maxPower));
  }
}
