
const int joyX = A0;
const int joyY = A1;
const int joyButton = 2;

void setup() {
  Serial.begin(9600);
  pinMode(joyButton, INPUT_PULLUP);
}

void loop() {
  int x = analogRead(joyX);
  int y = analogRead(joyY);

  String direction = "CENTER";

  if (x < 300) {
    direction = "RIGHT";
  }
  else if (x > 700) {
    direction = "LEFT";
  }
  else if (y < 300) {
    direction = "DOWN";
  }
  else if (y > 700) {
    direction = "UP";
  }

  if (digitalRead(joyButton) == LOW) {
    direction = "START";
  }

  Serial.println(direction);
  delay(150);
}
