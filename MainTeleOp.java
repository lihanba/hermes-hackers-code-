package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "Main Competition TeleOp", group = "Competition")
public class MainTeleOp extends LinearOpMode {

    // Drive motors - Control Hub
    private DcMotor FL, Fr, bl, br;

    // Mechanism motors - Expansion Hub
    private DcMotor sm1, sm2, im0;

    // Continuous Rotation Servos - Control Hub
    private CRServo cb0, pw1, pw2;

    private ElapsedTime runtime = new ElapsedTime();

    // CRServo power constants
    private static final double SERVO_FORWARD = 1.0;
    private static final double SERVO_REVERSE = -1.0;
    private static final double SERVO_STOP = 0.0;

    // Shooter power constants - INCREASED FOR FASTER SHOOTING
    private static final double SHOOTER_FULL_POWER = 1.0;    // Maximum power
    private static final double SHOOTER_HALF_POWER = 0.8;    // Increased from 0.5
    private static final double SHOOTER_LOW_POWER = 0.6;     // For close shots

    @Override
    public void runOpMode() {
        initializeHardware();

        telemetry.addLine("🤖 Robot Configured - Ready for Start!");
        telemetry.addLine("Gamepad1: Drive | Gamepad2: Mechanisms");
        telemetry.addLine("A/B: Claw Box, X/Y: Intake, Triggers: Shooter, Dpad: Pixel Wheels");
        telemetry.addLine("Shooter: Right=Full, Left=Half, Both=Low | Pixel Wheels: Always Running");
        telemetry.update();

        waitForStart();
        runtime.reset();

        while (opModeIsActive()) {
            driveControl();
            mechanismControl();
            updateTelemetry();
        }

        stopRobot();
    }

    private void initializeHardware() {
        // Initialize Drive Motors (Control Hub)
        FL = hardwareMap.get(DcMotor.class, "FL");
        Fr = hardwareMap.get(DcMotor.class, "Fr");
        bl = hardwareMap.get(DcMotor.class, "bl");
        br = hardwareMap.get(DcMotor.class, "br");

        // Set motor directions
        FL.setDirection(DcMotorSimple.Direction.REVERSE);
        bl.setDirection(DcMotorSimple.Direction.REVERSE);
        Fr.setDirection(DcMotorSimple.Direction.FORWARD);
        br.setDirection(DcMotorSimple.Direction.FORWARD);

        // Set brake behavior
        FL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        Fr.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        bl.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        br.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize Mechanism Motors (Expansion Hub)
        sm1 = hardwareMap.get(DcMotor.class, "sm1");
        sm2 = hardwareMap.get(DcMotor.class, "sm2");
        im0 = hardwareMap.get(DcMotor.class, "im0");

        sm1.setDirection(DcMotorSimple.Direction.FORWARD);
        sm2.setDirection(DcMotorSimple.Direction.REVERSE);
        im0.setDirection(DcMotorSimple.Direction.FORWARD);

        sm1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        sm2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        im0.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Initialize CRServos (Control Hub)
        cb0 = hardwareMap.get(CRServo.class, "cb0");
        pw1 = hardwareMap.get(CRServo.class, "pw1");
        pw2 = hardwareMap.get(CRServo.class, "pw2");

        // Stop all servos initially
        cb0.setPower(SERVO_STOP);
        pw1.setPower(SERVO_STOP);
        pw2.setPower(SERVO_STOP);

        telemetry.addData("Status", "All Hardware Initialized Successfully!");
        telemetry.update();
    }

    private void driveControl() {
        // Tank drive control
        double leftPower = -gamepad1.left_stick_y;
        double rightPower = -gamepad1.right_stick_y;

        // Precision mode with bumpers
        double speedMultiplier = 1.0;
        if (gamepad1.left_bumper) {
            speedMultiplier = 0.3; // Slow mode
        } else if (gamepad1.right_bumper) {
            speedMultiplier = 0.7; // Medium mode
        }

        // Apply power to drive motors
        FL.setPower(leftPower * speedMultiplier);
        bl.setPower(leftPower * speedMultiplier);
        Fr.setPower(rightPower * speedMultiplier);
        br.setPower(rightPower * speedMultiplier);
    }

    private void mechanismControl() {
        // Claw Box Servo (cb0) - Hold to move
        if (gamepad2.a) {
            cb0.setPower(SERVO_FORWARD); // Move forward
        } else if (gamepad2.b) {
            cb0.setPower(SERVO_REVERSE); // Move reverse
        } else {
            cb0.setPower(SERVO_STOP); // Stop
        }

        // Intake Motor (im0)
        if (gamepad2.x) {
            im0.setPower(1.0); // Intake in
        } else if (gamepad2.y) {
            im0.setPower(-1.0); // Intake out
        } else {
            im0.setPower(0.0); // Stop intake
        }

        // Shooter Motors (sm1, sm2) - FASTER SPEEDS
        if (gamepad2.right_trigger > 0.1 && gamepad2.left_trigger > 0.1) {
            // Both triggers pressed - Low power for close shots
            sm1.setPower(SHOOTER_LOW_POWER);
            sm2.setPower(SHOOTER_LOW_POWER);
        } else if (gamepad2.right_trigger > 0.1) {
            // Right trigger only - Full power for long shots
            sm1.setPower(SHOOTER_FULL_POWER);
            sm2.setPower(SHOOTER_FULL_POWER);
        } else if (gamepad2.left_trigger > 0.1) {
            // Left trigger only - Half power for medium shots
            sm1.setPower(SHOOTER_HALF_POWER);
            sm2.setPower(SHOOTER_HALF_POWER);
        } else {
            // No triggers - Stop shooter
            sm1.setPower(0.0);
            sm2.setPower(0.0);
        }

        // Pixel Wheel Servos (pw1, pw2) - ALWAYS RUNNING IN OPPOSITE DIRECTIONS
        // This creates continuous movement for feeding pixels
        pw1.setPower(SERVO_FORWARD);  // Always forward
        pw2.setPower(SERVO_REVERSE);  // Always reverse

        // Optional: Add speed control for pixel wheels with bumpers
        if (gamepad2.left_bumper) {
            // Slow pixel wheels
            pw1.setPower(SERVO_FORWARD * 0.5);
            pw2.setPower(SERVO_REVERSE * 0.5);
        } else if (gamepad2.right_bumper) {
            // Stop pixel wheels temporarily
            pw1.setPower(SERVO_STOP);
            pw2.setPower(SERVO_STOP);
        } else {
            // Normal speed pixel wheels
            pw1.setPower(SERVO_FORWARD);
            pw2.setPower(SERVO_REVERSE);
        }
    }

    private void updateTelemetry() {
        telemetry.addData("⏱️ Runtime", "%.1f sec", runtime.seconds());

        telemetry.addData("--- DRIVE SYSTEM ---", "");
        telemetry.addData("FL Power", "%.2f", FL.getPower());
        telemetry.addData("Fr Power", "%.2f", Fr.getPower());
        telemetry.addData("bl Power", "%.2f", bl.getPower());
        telemetry.addData("br Power", "%.2f", br.getPower());

        telemetry.addData("--- MECHANISM MOTORS ---", "");
        telemetry.addData("Shooter 1 (sm1)", "%.2f", sm1.getPower());
        telemetry.addData("Shooter 2 (sm2)", "%.2f", sm2.getPower());
        telemetry.addData("Intake (im0)", "%.2f", im0.getPower());

        telemetry.addData("--- CR SERVOS ---", "");
        telemetry.addData("Claw Box (cb0)", "%.2f", cb0.getPower());
        telemetry.addData("Pixel Wheel 1 (pw1)", "%.2f", pw1.getPower());
        telemetry.addData("Pixel Wheel 2 (pw2)", "%.2f", pw2.getPower());

        telemetry.addData("--- CONTROLS ---", "");
        telemetry.addData("Drive Speed", gamepad1.left_bumper ? "SLOW" : gamepad1.right_bumper ? "MEDIUM" : "FULL");

        // Shooter status
        String shooterStatus;
        if (gamepad2.right_trigger > 0.1 && gamepad2.left_trigger > 0.1) {
            shooterStatus = "LOW POWER";
        } else if (gamepad2.right_trigger > 0.1) {
            shooterStatus = "FULL POWER";
        } else if (gamepad2.left_trigger > 0.1) {
            shooterStatus = "HALF POWER";
        } else {
            shooterStatus = "OFF";
        }
        telemetry.addData("Shooter", shooterStatus);

        // Pixel wheel status
        String pixelStatus;
        if (gamepad2.right_bumper) {
            pixelStatus = "STOPPED";
        } else if (gamepad2.left_bumper) {
            pixelStatus = "SLOW";
        } else {
            pixelStatus = "RUNNING";
        }
        telemetry.addData("Pixel Wheels", pixelStatus);

        telemetry.update();
    }

    private void stopRobot() {
        // Stop all motors
        FL.setPower(0);
        Fr.setPower(0);
        bl.setPower(0);
        br.setPower(0);

        sm1.setPower(0);
        sm2.setPower(0);
        im0.setPower(0);

        // Stop all CRServos
        cb0.setPower(SERVO_STOP);
        pw1.setPower(SERVO_STOP);
        pw2.setPower(SERVO_STOP);

        telemetry.addLine("🛑 Robot Stopped Safely");
        telemetry.update();
    }
}