# Arduino Joystick Snake Game
Java Swing desktop game controlled by an Arduino Uno joystick through USB serial communication.

## Overview
The Arduino reads joystick inputs and sends text commands to the Java game. The GUI displays the snake, food, score and connection status. Keyboard controls provide a fallback.

## Components
- Arduino Uno
- Analog joystick module with push button
- Five jumper wires
- USB cable and Windows computer

## Repository structure
- `Arduino/JoystickController/`: physical Arduino sketch
- `java-app/src/`: Java source (to be extracted from SnakeArduino.zip)
- `wokwi/`: simulation source
- `docs/`: project report and screenshots

## How to run
Upload JoystickController.ino using Arduino IDE, connect the board by USB and check its COM port. The Java source uses COM8; adjust it if necessary. Close Arduino Serial Monitor before running the game. Install a JDK and run these commands in the folder containing Main.java:
```cmd
javac Main.java
java Main
```
Press the joystick button or Space to start; use joystick or arrow keys to steer.

## Serial protocol
9600 baud, 8N1; newline-delimited text: UP, DOWN, LEFT, RIGHT, START, CENTER. Arduino sends messages approximately every 150 ms. Java receives through Windows PowerShell; CENTER is ignored and repeated START messages are suppressed. No Java-to-Arduino commands are implemented.

## Documentation
https://aho1212.github.io/Arduino-Joystick-Snake-Game/
