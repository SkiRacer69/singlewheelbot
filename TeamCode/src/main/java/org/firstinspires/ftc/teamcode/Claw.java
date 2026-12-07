package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Controls the intake motor, the transfer motor and the ramp servo.
 *
 * Intaking: ramp DOWN, intake motor on, transfer motor OFF. Balls wait inside the robot.
 * Shooting: ramp UP first, then the transfer motor (and the intake) push balls into the shooter.
 */
public class Claw {
    // Hardware names. These must match the Driver Station "Configure Robot" screen.
    private static final String INTAKE_MOTOR_NAME = "intakeMotor";
    private static final String TRANSFER_MOTOR_NAME = "transferMotor";
    private static final String RAMP_SERVO_NAME = "transferServo";

    // Ramp servo positions. STARTING GUESSES: tune on the robot until the ramp sits fully
    // down for intaking and fully up for shooting.
    private static final double RAMP_DOWN = 0.0;
    private static final double RAMP_UP = 0.5;

    // How long to wait after raising the ramp before the transfer starts pushing balls.
    // STARTING GUESS: about how long the servo takes to get all the way up.
    private static final long RAMP_RAISE_MS = 300;

    // Intake power while picking up balls.
    private static final double INTAKE_POWER = 1.0;
    // Power for the transfer (and intake) while feeding the shooter. 0.6 is what the old
    // robot fed at; raise it if shots are too slow to come out, lower it if they jam.
    private static final double SHOT_FEED_POWER = 0.6;

    private final DcMotor intakeMotor;
    private final DcMotor transferMotor;
    private final Servo rampServo;

    // When the ramp was last raised, or -1 while it is down.
    private long rampRaisedAtMs = -1;

    public Claw(HardwareMap hardwareMap) {
        intakeMotor = hardwareMap.get(DcMotor.class, INTAKE_MOTOR_NAME);
        transferMotor = hardwareMap.get(DcMotor.class, TRANSFER_MOTOR_NAME);
        rampServo = hardwareMap.get(Servo.class, RAMP_SERVO_NAME);
        // If a motor spins the wrong way, change FORWARD to REVERSE here.
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        transferMotor.setDirection(DcMotorSimple.Direction.FORWARD);
    }

    /** Pick up balls: ramp down, intake on, transfer off. */
    public void intake() {
        lowerRamp();
        intakeMotor.setPower(INTAKE_POWER);
        transferMotor.setPower(0.0);
    }

    /**
     * Fire: call every loop while the fire button is held. Raises the ramp, waits for it to
     * get up, then runs the transfer and intake to push balls into the shooter.
     */
    public void shoot() {
        long now = System.currentTimeMillis();
        if (rampRaisedAtMs < 0) {
            rampServo.setPosition(RAMP_UP);
            rampRaisedAtMs = now;
        }
        if (now - rampRaisedAtMs >= RAMP_RAISE_MS) {
            transferMotor.setPower(SHOT_FEED_POWER);
            intakeMotor.setPower(SHOT_FEED_POWER);
        } else {
            // ramp still moving: hold the balls
            transferMotor.setPower(0.0);
            intakeMotor.setPower(0.0);
        }
    }

    public void lowerRamp() {
        rampServo.setPosition(RAMP_DOWN);
        rampRaisedAtMs = -1;
    }

    /** Stop the intake and transfer motors. The ramp stays where it is. */
    public void stopMotors() {
        intakeMotor.setPower(0.0);
        transferMotor.setPower(0.0);
    }
}
