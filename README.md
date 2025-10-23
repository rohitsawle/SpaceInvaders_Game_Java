# 🛸 Space Invaders (Java Swing)

A simple yet fun **Space Invaders clone** built with **Java Swing**.  
Move your spaceship, shoot down aliens, and rack up your score! 🚀

---

## 🎮 Features
- Classic **2D arcade shooter** gameplay
- Smooth movement and shooting using keyboard controls
- Multiple alien types and levels that increase in difficulty
- Score tracking
- Game over and restart functionality
- Works entirely offline — no external libraries needed

---

## 🧠 Game Controls
| Key                         | Action          |
|-----------------------------|-----------------|
| **← / A**                   | Move ship left  |
| **→ / D**                   | Move ship right |
| **Space**                   | Fire bullet     |
| **Space (after Game Over)** | Restart game    |

---

## ⚙️ How to Run

### 1️⃣ Prerequisites
- **Java 17 or higher** (JDK installed and added to PATH)
- Works on Windows, macOS, or Linux

To check your Java version:
```bash
java -version
```

---

### 2️⃣ Compile the source
Make sure both files are in the same folder:
```
App.java
SpaceInvaders.java
```

Then open a terminal (or command prompt) in that folder and run:
```bash
javac App.java SpaceInvaders.java
```

---

### 3️⃣ Run the game
After successful compilation, run:
```bash
java App
```

---

## 🧩 How It Works
- The `App` class creates the game window using `JFrame`.
- The `SpaceInvaders` class extends `JPanel` and:
    - Handles drawing of the ship, aliens, and bullets.
    - Manages game logic, collision detection, and level progression.
    - Uses a `Timer` (60 FPS) to continuously update and repaint the game.

---

## 🛠️ Improvements You Can Add
- Player lives and health system
- Alien projectiles and shields
- Sound effects (using `javax.sound.sampled`)
- High score saving (to file or database)
- Fullscreen or resizable scaling
- Animated sprites and smoother visuals

---

