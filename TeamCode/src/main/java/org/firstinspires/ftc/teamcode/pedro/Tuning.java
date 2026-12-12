package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.config.Constants;
import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.Tests;

public class Tuning {
  @Tuner
  public static Procedure mecanumTuner() {
    return new MecanumTuner();
  }

  @Tuner
  public static Procedure tests() {
    return new Tests(
        hardwareMap -> new Mecanum(hardwareMap, Constants.DriveConstants.driveConfig), null, null);
  }

  //
  //  @Tuner
  //  public static Procedure foresightTuner() {
  //    return new ForesightTuner((hardwareMap) -> new PinpointLocalizer(hardwareMap,
  // Constants.localizerConfig), (hardwareMap) -> new Mecanum(hardwareMap,
  // Constants.drivetrainConfig));
  //  }

  public static Follower create(HardwareMap h) {
    return new Follower(
        //        new PinpointLocalizer(h, localizerConfig),
        null, new Mecanum(h, Constants.DriveConstants.driveConfig), null
        //        new Foresight(foresightConfig)
        );
  }
}
