Snake Game — Terminal Version

Snake Game is a Java console game based on the classic Snake game. It has five levels, account and guest play, a leaderboard, saved progress and game history, and a shield power-up.

## Requirements

- Java Development Kit (JDK) installed
- PowerShell, Command Prompt, or another terminal
- No extra libraries are required

## Start Playing

At the first menu, choose Login, Sign Up, Play as Guest, or Quit. After logging in or choosing guest play, use the main menu to play, view the leaderboard or progress, read the instructions, log out, or quit.

## Controls

The game asks for input in the terminal. Type a direction and press Enter. You can enter up to five moves at once, such as ddw. Press Enter without a direction to keep moving straight.

- W: move up
- A: move left
- S: move down
- D: move right
- P: open the pause menu
- B: return to the main menu
- Q: quit the current game

Eat apples to score points and clear each level. Avoid the walls, rocks, and the snake's body. Earn stars to unlock later levels. The shield power-up can protect the snake from one crash.

## Saved Data

The game saves registered accounts, scores, progress, and game history in users.txt, scores.txt, progress.txt, and history.txt. These files are created in the folder where you run the game. Run it from this same folder each time to use the same saved data. Guest scores and progress are not saved.

Passwords are stored as readable text, and password-recovery codes are shown in the terminal rather than sent by email. Use test information only.
