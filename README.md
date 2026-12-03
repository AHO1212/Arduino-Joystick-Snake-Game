# Arduino Joystick Snake Game

**Course Paper — Java Swing GUI ↔ Arduino Uno via USB Serial**

A desktop Snake game controlled by joystick input from an Arduino Uno. The Arduino reads analog movement and transmits text commands to the Java Swing application. The GUI displays the snake, food, score, and serial connection status.

## Components

- Arduino Uno
- Analog joystick module with integrated push button
- Five jumper wires
- USB cable
- Windows computer with Java Development Kit (JDK)

## Repository structure

| Path | Description |
| --- | --- |
| [Arduino/JoystickController/JoystickController.ino](Arduino/JoystickController/JoystickController.ino) | **Original physical Arduino sketch demonstrated to the instructor** |
| [java-app/src/Main.java](java-app/src/Main.java) | Original, compilable Java Swing game |
| [wokwi/sketch.ino](wokwi/sketch.ino) | Original Wokwi simulation sketch |
| [wokwi/diagram.json](wokwi/diagram.json) | Wokwi circuit configuration |
| [docs/index.html](docs/index.html) | GitHub Pages course paper report |
| [docs/screenshots/](docs/screenshots/) | GUI, Wokwi tests and physical laboratory photograph |
| [docs/images/wiring-diagram.svg](docs/images/wiring-diagram.svg) | Annotated connection diagram |

The Wokwi simulation sketch has different button and directional mappings from the physical Arduino sketch. Both are preserved separately **without changing the original files**.

## How to run

### Arduino (physical device)

1. Open `Arduino/JoystickController/JoystickController.ino` in Arduino IDE.
2. Select the Arduino Uno board and the correct COM port, then upload the sketch.
3. Connect the analog joystick: VCC → 5V, GND → GND, VRx → A0, VRy → A1, SW → D2.
4. Connect the Arduino by USB. Close the Arduino IDE Serial Monitor before running the Java application.

### Java application (Windows)

1. Install a JDK (the project has been compiled and opened with JDK 27).
2. Open Command Prompt in the `java-app/src` directory.
3. Compile and run:

```cmd
javac Main.java
java Main
```

The program opens a 600 × 600 Snake game. Arrow keys move the snake; Space starts or restarts after losing. Without a physical Arduino the GUI can still run, displaying **Arduino Disconnected**. The serial port is currently **hard-coded to COM8** in `Main.java`; the port must match the connected board if using hardware.

## Serial protocol

- Communication: **9600 baud, 8 data bits, no parity, 1 stop bit (8N1)**
- Direction: **Arduino → Java**
- Format: newline-delimited plain-text messages via `Serial.println`
- Transmission interval: approximately **150 ms** per loop

| Message | Meaning |
| --- | --- |
| `UP`, `DOWN`, `LEFT`, `RIGHT` | Change direction |
| `START` | Begin or restart the game |
| `CENTER` | Joystick neutral; ignored by Java |

The supplied physical Arduino sketch uses analog thresholds of 300 and 700. **It emits START when the pushbutton input reads HIGH;** because the input uses `INPUT_PULLUP`, HIGH normally corresponds to an unpressed switch. The separate Wokwi sketch emits START when LOW (pressed). This difference is retained to preserve the original project and documented as a limitation. Java reads serial messages through a Windows PowerShell process. It does not send commands back to Arduino.

## Documentation

**[Read the complete GitHub Pages report](https://aho1212.github.io/Arduino-Joystick-Snake-Game/)**.

The report covers the overview, components, wiring, Java GUI, serial protocol, implementation, results and reflection.

## Demonstration

![Physical laboratory demonstration](docs/screenshots/08-hardware-demo.jpeg)

[Java GUI screenshot](docs/screenshots/07-java-gui.png) · [Simulation evidence](docs/screenshots/)
