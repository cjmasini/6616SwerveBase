package frc.robot;

import com.pathplanner.lib.config.PIDConstants;
import com.pathplanner.lib.controllers.PPHolonomicDriveController;
import com.pathplanner.lib.controllers.PathFollowingController;
import com.pathplanner.lib.path.PathConstraints;

import edu.wpi.first.apriltag.AprilTagFieldLayout;
import edu.wpi.first.apriltag.AprilTagFields;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.geometry.Translation3d;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import edu.wpi.first.math.util.Units;

/**
 * The Constants class provides a convenient place for teams to hold robot-wide
 * numerical or boolean constants. This
 * class should not be used for any other purpose. All constants should be
 * declared globally (i.e. public static). Do
 * not put anything functional in this class.
 *
 * <p>
 * It is advised to statically import this class (or one of its inner classes)
 * wherever the constants are needed, to reduce verbosity.
 */
public final class Constants {
    public static final class CANIdConstants {
        // Drive Motor CAN Ids
        public static final int FRONT_LEFT_DRIVE_CAN_ID = 7;
        public static final int FRONT_RIGHT_DRIVE_CAN_ID = 1;
        public static final int BACK_LEFT_DRIVE_CAN_ID = 3;
        public static final int BACK_RIGHT_DRIVE_CAN_ID = 5;

        public static final int FRONT_LEFT_STEERING_CAN_ID = 8;
        public static final int FRONT_RIGHT_STEERING_CAN_ID = 2;
        public static final int BACK_LEFT_STEERING_CAN_ID = 4;
        public static final int BACK_RIGHT_STEERING_CAN_ID = 6;

        // Example Motor CAN Ids
        public static final int EXAMPLE_THRIFTY_NOVA_MOTOR_ID = 98;
        public static final int EXAMPLE_SPARK_MAX_MOTOR_ID = 99;
        public static final int EXAMPLE_CANRANGE_ID = 100;
        public static final int PIGEON_GYRO_CAN_ID = 21;
    }

    public static final class RobotConstants {
        // Chassis configuration
        public static final double WHEEL_BASE = Units.inchesToMeters(29.5);
        // Distance between centers of right and left or front and back wheels on robot
        public static final SwerveDriveKinematics DRIVE_KINEMATICS = new SwerveDriveKinematics(
                new Translation2d(WHEEL_BASE / 2, WHEEL_BASE / 2),
                new Translation2d(WHEEL_BASE / 2, -WHEEL_BASE / 2),
                new Translation2d(-WHEEL_BASE / 2, WHEEL_BASE / 2),
                new Translation2d(-WHEEL_BASE / 2, -WHEEL_BASE / 2));

        // Angular offsets of the modules relative to the chassis in radians
        public static final double FRONT_LEFT_CHASSIS_ANGULAR_OFFSET = -Math.PI / 2;
        public static final double FRONT_RIGHT_CHASSIS_ANGULAR_OFFSET = 0;
        public static final double BACK_LEFT_CHASSIS_ANGULAR_OFFSET = Math.PI;
        public static final double BACK_RIGHT_CHASSIS_ANGULAR_OFFSET = Math.PI / 2;

        // Hold time on motor brakes when disabled
        public static final double WHEEL_LOCK_TIME = 10; // seconds

        public static final double GYRO_OFFSET = 180;

        // Enum for auto-orienting to field directions
        public enum Direction {
            FORWARD, BACKWARD, LEFT, RIGHT
        }
    }

    public static final class ModuleConstants {
        public static final double MAX_ANGULAR_SPEED = 2 * Math.PI; // radians per second

        // Calculations required for driving motor conversion factors and feed forward

        // The MAXSwerve module can be configured with one of three pinion gears: 12T
        // (Low),
        // 13T (Medium), or 14T (High).

        public static final int DRIVE_MOTOR_PINION_TEETH = 13;

        public static final double DRIVE_MOTOR_FREE_SPEED_RPM = 6784;
        public static final double WHEEL_CIRCUMFERENCE_IN_METERS = 0.23938936;
        // 45 teeth on the wheel's bevel gear, 22 teeth on the first-stage spur gear, 15
        // teeth on the bevel pinion
        public static final double DRIVE_MOTOR_REDUCTION = (45.0 * 22) / (DRIVE_MOTOR_PINION_TEETH * 15);
        public static final double DRIVE_WHEEL_FREE_SPEED_IN_MPS = (DRIVE_MOTOR_FREE_SPEED_RPM / 60
                * WHEEL_CIRCUMFERENCE_IN_METERS)
                / DRIVE_MOTOR_REDUCTION;
    }

    public static final class OperatorConstants {
        public static final double DRIVE_DEADBAND = 0.05;
        public static final double DPAD_SPEED_REGULATOR = .25;
    }

    public static final class AutonConstants {
        // PID constants for holonomic auto control (PathPlanner)
        // TODO: Tune these values on the real robot
        public static final PIDConstants TRANSLATION_PID = new PIDConstants(1.3, 0.0, 0.0);
        public static final PIDConstants ANGLE_PID = new PIDConstants(0.01, 0.0, 0.0);

        // Holonomic controller used by AutoBuilder
        public static final PathFollowingController AUTON_CONTROLLER = new PPHolonomicDriveController(
                TRANSLATION_PID,
                ANGLE_PID);

        // TODO: Fine tune these values
        // On-the-fly PathPlanner constraints
        // Linear constraints (m/s, m/s^2)
        public static final double MAX_AUTO_SPEED_MPS = 3.0;
        public static final double MAX_AUTO_ACCEL_MPS2 = 3.0;

        // Angular constraints (rad/s, rad/s^2)
        public static final double MAX_AUTO_ANGULAR_SPEED_RAD_PER_SEC = Math.toRadians(360.0);
        public static final double MAX_AUTO_ANGULAR_ACCEL_RAD_PER_SEC = Math.toRadians(540.0);

        public static final PathConstraints ON_THE_FLY_PATH_CONSTRAINTS = new PathConstraints(
                AutonConstants.MAX_AUTO_SPEED_MPS,
                AutonConstants.MAX_AUTO_ACCEL_MPS2,
                AutonConstants.MAX_AUTO_ANGULAR_SPEED_RAD_PER_SEC,
                AutonConstants.MAX_AUTO_ANGULAR_ACCEL_RAD_PER_SEC);
    }

    public static final class VisionConstants {
                 public static final AprilTagFieldLayout APRIL_TAG_LAYOUT =
                 AprilTagFieldLayout.loadField(AprilTagFields.kDefaultField);

        public static final String FRONT_RIGHT_CAMERA_NAME = "limelight";
        // +X = forward from robot center, +Y = left from robot center (meters)
        //
        private static final Translation2d FRONT_RIGHT_CAMERA_TRANSLATION = new Translation2d(
                Units.inchesToMeters(9), // forward (meters from robot center)
                Units.inchesToMeters(9) // left/right (meters from robot center, left is +)
        );
        // Height of camera lens above floor (meters)
        private static final double FRONT_RIGHT_LIMELIGHT_HEIGHT = Units.inchesToMeters(9.5);
        // Camera orientation relative to robot frame
        // (roll = around X, pitch = around Y, yaw = around Z)
        private static final Rotation2d FRONT_RIGHT_LIMELIGHT_ROLL = Rotation2d.fromDegrees(0.0);
        private static final Rotation2d FRONT_RIGHT_LIMELIGHT_PITCH = Rotation2d.fromDegrees(-20.0); // looking slightly
                                                                                                     // down
        private static final Rotation2d FRONT_RIGHT_LIMELIGHT_YAW = Rotation2d.fromDegrees(0.0); // facing straight
                                                                                                 // forward
        public static final Transform3d FRONT_RIGHT_LIMELIGHT_TRANSFORM = new Transform3d(
                new Translation3d(
                        FRONT_RIGHT_CAMERA_TRANSLATION.getX(),
                        FRONT_RIGHT_CAMERA_TRANSLATION.getY(),
                        FRONT_RIGHT_LIMELIGHT_HEIGHT),
                new Rotation3d(
                        FRONT_RIGHT_LIMELIGHT_ROLL.getRadians(),
                        FRONT_RIGHT_LIMELIGHT_PITCH.getRadians(),
                        FRONT_RIGHT_LIMELIGHT_YAW.getRadians()));
    }

}
