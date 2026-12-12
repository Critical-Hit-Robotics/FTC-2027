package org.firstinspires.ftc.teamcode.subsystems.vision;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Subsystem;

import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.Velocity;
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.TurretSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.vision.interfaces.HardwareVision;
import org.firstinspires.ftc.teamcode.subsystems.vision.interfaces.LimelightVision;
import org.firstinspires.ftc.teamcode.subsystems.vision.interfaces.VisionInterface;
import org.firstinspires.ftc.teamcode.subsystems.vision.targets.ClusterTarget;
import org.firstinspires.ftc.teamcode.util.PoseMath;
import org.firstinspires.ftc.teamcode.config.Constants.VisionConstants;
import org.firstinspires.ftc.teamcode.config.Constants.DashboardConstants;

import java.util.List;
import java.util.stream.Collectors;

public class VisionSubsystem implements Subsystem {

  private final VisionInterface vision;
  private final Drivetrain drivetrain;
  private final ShooterSubsystem shooter;
  private final TurretSubsystem turret;

  public VisionSubsystem(
      HardwareMap hardwareMap,
      Drivetrain drivetrain,
      ShooterSubsystem shooter,
      TurretSubsystem turret) {
    this.drivetrain = drivetrain;
    this.shooter = shooter;
    this.turret = turret;

    switch (VisionConstants.visionType) {
      case NATIVE:
        vision = new HardwareVision(BuiltinCameraDirection.BACK);
        break;

      case LIMELIGHT:
        vision = new LimelightVision(hardwareMap);
        break;

      default:
        vision = new HardwareVision(hardwareMap, VisionConstants.webcamKey);
    }
  }

  @Override
  public void periodic() {
    vision.periodic();

    // Find the angle at which the turret should be aiming
    final ClusterTarget hive = getClosestHive();

    if (hive == null) {
      return;
    }

    final Pose3D targetHub = getClosestHive().targetPose;
    final Position hubPosition = targetHub.getPosition();
    final Pose3D currentPose = drivetrain.getRobotPose();
    final Velocity currentVelocity = drivetrain.getRobotVelocity();

    double time =
        shooter.timeOfFlight(
            PoseMath.distance2d(currentPose.getPosition(), hubPosition, DistanceUnit.CM));

    for (int i = 0; i < 5; i++) {
      Position projectedRobot =
          PoseMath.advance2d(currentPose.getPosition(), currentVelocity, time, DistanceUnit.CM);
      double distance = PoseMath.distance2d(projectedRobot, hubPosition, DistanceUnit.CM);

      time = shooter.timeOfFlight(distance);
    }

    Position finalProjectedPosition =
        PoseMath.advance2d(currentPose.getPosition(), currentVelocity, time, DistanceUnit.CM);

    double finalPositionDistance =
        PoseMath.distance2d(finalProjectedPosition, hubPosition, DistanceUnit.CM);

    double requiredAngle = shooter.getAngle(finalPositionDistance, DistanceUnit.CM);

    double globalRequiredAngle =
        PoseMath.wrapAngle(
            Math.atan2(
                finalProjectedPosition.y - hubPosition.y, finalProjectedPosition.x - hubPosition.x),
            AngleUnit.RADIANS);

    // We need to find out what angle our turret needs to face.
    // global = base + local
    // base = robot orientation
    // local = global - base

    double turretRequiredAngle =
        globalRequiredAngle - currentPose.getOrientation().getPitch(AngleUnit.DEGREES);

    shooter.setAngle(requiredAngle);
    turret.setAngle(turretRequiredAngle);
  }

  public ClusterTarget getClosestHive() {
    List<ClusterTarget> targets =
        vision.getTargets().stream()
            .filter(x -> {
              boolean isCluster = x instanceof ClusterTarget;
              if (isCluster) {
                ClusterTarget target = (ClusterTarget) x;
                return target.tagAlliance == DashboardConstants.alliance;
              }

              return false;
            })
            .map(x -> (ClusterTarget) x)
            .collect(Collectors.toList());

    if (targets.isEmpty()) {
      return null;
    }

    Position currentPosition = drivetrain.getRobotPose().getPosition();

    ClusterTarget closest = targets.stream().findFirst().get();
    double closestDistance =
        PoseMath.distance2d(closest.targetPose.getPosition(), currentPosition, DistanceUnit.CM);

    for (ClusterTarget target : targets) {
      double currentDist =
          PoseMath.distance2d(target.targetPose.getPosition(), currentPosition, DistanceUnit.CM);

      if (currentDist < closestDistance) {
        closest = target;
        closestDistance = currentDist;
      }
    }

    return closest;
  }
}
