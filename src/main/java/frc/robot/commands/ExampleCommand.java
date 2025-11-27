package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.ExampleSubsystem;

/**
 * Example command that spins two example motors while the command is running.
 *
 * This file is intentionally written with extra comments to help new
 * programmers learn how WPILib's command-based structure works. Each method
 * inside a command has a specific purpose, and understanding the flow of these
 * methods is key to writing clear, safe robot code.
 */
public class ExampleCommand extends Command {

    private final ExampleSubsystem exampleSubsystem;

    // This variable is used to check if a game piece is loaded when we initialize
    // the command.
    private boolean gamePieceLoaded;

    /**
     * Distance threshold (in inches) for this example command.
     *
     * This command represents a generic shooting mechanism that only fires if it
     * detects a game piece to shoot. The distance sensor reads less than 10 inches
     * when a piece is loaded.
     */
    private static final double GAMEPIECE_DETECTION_THRESHOLD = 10.0;

    /**
     * Creates a new ExampleCommand.
     *
     * @param exampleSubsystem The subsystem used by this command.
     *
     *                         This example command spins two motors to demonstrate
     *                         how to write a command
     *                         that actively controls a subsystem.
     */
    public ExampleCommand(ExampleSubsystem exampleSubsystem) {
        this.exampleSubsystem = exampleSubsystem;
        this.gamePieceLoaded = true;

        // Declaring requirements tells the CommandScheduler that this command
        // needs exclusive access to this subsystem while running. If another command
        // tries to use the same subsystem, WPILib will automatically stop whichever
        // command is lower priority.
        addRequirements(exampleSubsystem);
    }

    // ------------------ Command Lifecycle Methods ------------------ //
    // The CommandScheduler calls these at the appropriate times.
    // Many commands do not need to override all lifecycle methods.

    /**
     * Called once when the command is first scheduled (like setup() in Arduino).
     *
     * Use this for resetting sensors, initializing timers, or performing any
     * one-time setup work before the command runs repeatedly.
     *
     * For this example, we first read the distance from the CANrange sensor. If
     * the distance is greater than 10 inches (meaning no game piece is detected),
     * we mark the command as finished.
     */
    @Override
    public void initialize() {
        double exampleDistance = this.exampleSubsystem.getExampleDistanceInches();

        // If we don't have a game piece loaded (distance >= 10 inches), end the
        // command immediately.
        if (exampleDistance >= GAMEPIECE_DETECTION_THRESHOLD) {
            this.gamePieceLoaded = false;
        }
    }

    /**
     * Called every 20ms while the command is running (like loop() in Arduino).
     *
     * This is the main body of the command. Anything you want to happen
     * continuously (moving motors, checking sensors, adjusting speed) goes here.
     *
     * In this example, we simply set one motor to spin forward and the other
     * motor to spin backward.
     */
    @Override
    public void execute() {
        this.exampleSubsystem.setSparkMaxSpeed(1);
        this.exampleSubsystem.setThriftyNovaSpeed(-1);
    }

    /**
     * Determines when the command should stop running on its own.
     *
     * Before each cycle of execute(), the CommandScheduler calls this method to
     * decide whether the command should continue running.
     *
     * Returning true ends the command immediately. Returning false lets the
     * command continue until interrupted.
     *
     * This command stops once the range sensor reports a distance greater than
     * 10 inches (indicating the game piece has already been shot).
     */
    @Override
    public boolean isFinished() {
        // If we detected no game piece during initialization, end immediately.
        if (!this.gamePieceLoaded) {
            return true;
        }

        // Read the current distance from the sensor.
        double exampleDistance = this.exampleSubsystem.getExampleDistanceInches();

        // End once the game piece is no longer detected.
        return exampleDistance > GAMEPIECE_DETECTION_THRESHOLD;
    }

    /**
     * Called when the command ends — either because:
     * 1) isFinished() returned true, or
     * 2) another command interrupted this one.
     *
     * The 'interrupted' parameter indicates whether another command took over the
     * subsystem. Some subsystems may behave differently when interrupted versus
     * ending normally.
     *
     * This is a good place to safely stop motors or return the subsystem to a
     * known state so nothing keeps spinning after the command ends.
     */
    @Override
    public void end(boolean interrupted) {
        // Our subsystem has a cancel() helper that stops both motors.
        // Other commands may need more complex behavior (like reversing or holding).
        this.exampleSubsystem.cancel();
    }
}
