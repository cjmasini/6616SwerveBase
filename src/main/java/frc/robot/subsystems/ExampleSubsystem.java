package frc.robot.subsystems;

import com.revrobotics.spark.SparkBase.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkMaxConfig;
import com.thethriftybot.ThriftyNova;

import com.ctre.phoenix6.hardware.CANrange;
import edu.wpi.first.units.Units;

import frc.robot.Constants.CANIdConstants;

/**
 * Example subsystem demonstrating motor controller and sensor usage.
 * 
 * This subsystem shows how to:
 * - Initialize and configure a ThriftyNova motor.
 * - Initialize and configure a SparkMax motor.
 * - Read distance from a CTRE CANrange Time-of-Flight sensor.
 * 
 * The extra comments in this file are meant to help new programmers understand
 * both WPILib subsystems and vendor device APIs.
 * 
 * @author Team 6616 - Mechanical Pumas
 */
public class ExampleSubsystem extends CancelableSubsystemBase {

    /**
     * Example of a ThriftyNova motor controller.
     * 
     * This might represent a mechanism like an intake or shooter.
     */
    private final ThriftyNova thriftyNovaMotor;

    /**
     * Example of a SparkMax motor controller.
     * 
     * This might represent a mechanism like an intake or shooter.
     */
    private final SparkMax sparkMaxMotor;

    /**
     * Example of a CTRE CANrange Time-of-Flight (ToF) distance sensor.
     * 
     * This sensor measures distance to an object in front of it using a laser.
     */
    private final CANrange exampleRangeSensor;

    /**
     * Initialize {@link ExampleSubsystem}.
     * 
     * When initializing a subsystem, make sure to:
     * - Give the subsystem a descriptive name.
     * - Initialize all motor controllers with a CAN ID from the CANIdConstants
     * file.
     * - Initialize any sensors (such as the CANrange) with their CAN IDs as well.
     */
    public ExampleSubsystem() {
        this.setName("Example Subsystem");

        // ============================= Nova setup =============================
        // The ThriftyNova is a CAN motor controller from The Thrifty Bot.
        // Here we set up basic "safe" settings that work for most mechanisms.
        this.thriftyNovaMotor = new ThriftyNova(
                CANIdConstants.EXAMPLE_THRIFTY_NOVA_MOTOR_ID,
                ThriftyNova.MotorType.NEO);

        // Reset to factory defaults to ensure we start from a known configuration.
        thriftyNovaMotor.factoryReset();

        // If the wheel shouldn't spin freely when not in use, use brake = true.
        // Brake mode actively resists motion when no power is applied.
        thriftyNovaMotor.setBrakeMode(true);

        // Set inversion in code instead of relying on flashing settings.
        // This makes it easy to track and change direction later if needed.
        thriftyNovaMotor.setInversion(false);

        // 40 Amps and 12 volts are safe settings for many mechanisms.
        // Even if we stall a motor, it shouldn't break with these limits.
        // Start with these and adjust upwards or downwards as necessary.
        thriftyNovaMotor.setMaxCurrent(ThriftyNova.CurrentType.STATOR, 40.0);
        thriftyNovaMotor.setVoltageCompensation(12.0);

        // ============================= Spark Max setup =============================
        // The SparkMax is another CAN motor controller from REV Robotics.
        this.sparkMaxMotor = new SparkMax(
                CANIdConstants.EXAMPLE_SPARK_MAX_MOTOR_ID,
                MotorType.kBrushless);

        // As of 2025, the SparkMax uses a configuration object to set up.
        // Older code examples may show direct method calls on the SparkMax object
        // itself.
        SparkMaxConfig exampleSparkMaxConfig = new SparkMaxConfig();

        // If the wheel shouldn't spin freely when not in use, use kBrake.
        // Otherwise use kCoast to let it spin down naturally.
        exampleSparkMaxConfig.idleMode(IdleMode.kBrake);

        // Set inversion as necessary in code.
        // Flashing inversion onto SparkMax controllers can fail or be confusing;
        // configuring it in code keeps it visible and version-controlled.
        exampleSparkMaxConfig.inverted(false);

        // 40 Amps and 12 volts are safe settings for most mechanisms.
        // Even if we stall a motor it shouldn't break with these settings.
        exampleSparkMaxConfig.smartCurrentLimit(40);
        exampleSparkMaxConfig.voltageCompensation(12.0);

        // Configure the SparkMax to use the config.
        // ResetMode.kResetSafeParameters makes sure unsafe params are reset.
        sparkMaxMotor.configure(
                exampleSparkMaxConfig,
                ResetMode.kResetSafeParameters,
                null);

        // ============================= CANrange ToF sensor setup
        // =============================
        // The CANrange is a Time-of-Flight sensor (measures distance using lasers) from
        // CTRE.
        // It communicates over CAN, just like a motor controller.
        this.exampleRangeSensor = new CANrange(CANIdConstants.EXAMPLE_CANRANGE_ID);
    }

    /**
     * Example function to set the ThriftyNova motor speed.
     * 
     * @param speed
     *              Speed (-1 to 1) to set the ThriftyNova motor at.
     * 
     *              Positive and negative values typically represent opposite
     *              directions. Keep in mind this direction can be flipped in
     *              initialization using setInversion() if needed.
     */
    public void setThriftyNovaSpeed(double speed) {
        this.thriftyNovaMotor.set(speed);
    }

    /**
     * Example function to set the SparkMax motor speed.
     * 
     * @param speed
     *              Speed (-1 to 1) to set the SparkMax motor at.
     * 
     *              As with the ThriftyNova, positive and negative values represent
     *              opposite directions and depend on the motor wiring and
     *              inversion.
     */
    public void setSparkMaxSpeed(double speed) {
        this.sparkMaxMotor.set(speed);
    }

    /**
     * Example function to read distance from the CANrange sensor.
     * 
     * @return The measured distance in inches to the nearest object in front of
     *         the sensor.
     *
     *         - CANrange.getDistance() returns a "StatusSignal" that wraps a
     *         Distance measurement.
     *         - We call getValue() to get the Distance object.
     *         - Then we convert that Distance to inches using the WPILib Units API.
     *         - The CANrange automatically updates this value at a high rate on
     *         the CAN bus.
     */
    public double getExampleDistanceInches() {
        var distanceSignal = this.exampleRangeSensor.getDistance();
        // Convert the Distance measure into inches for easy use in your code.
        return distanceSignal.getValue().in(Units.Inches);
    }

    /**
     * Cancel function to stop all motors in the subsystem.
     * 
     * Our CancelableSubsystemBase design pattern calls each subsystem's
     * cancel() function to safely stop all robot actions.
     * 
     * This is where we make sure every motor in this subsystem is set to zero.
     * Note that sensors like the CANrange do not need to be "stopped" here.
     */
    public void cancel() {
        this.sparkMaxMotor.set(0);
        this.thriftyNovaMotor.set(0);
    }
}