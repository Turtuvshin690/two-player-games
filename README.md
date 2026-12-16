# 2 Player Games (Android)

Offline 2-player games on one phone - no internet, no account. Like the Play Store "2 player games" apps, pass-and-play style.

## Games

- **Air Hockey 2P** - both players drag their own paddle (multitouch). First to 5.
- **Tic Tac Toe** - P1 is X, P2 is O. Scores carry across rounds.
- **Tap Race** - both players tap their half as fast as they can. First to 25 taps.

P1 is the bottom / blue player, P2 is the top / red player. Use "< Menu" (top-left in each game) to go back.

## Download on your phone

Open the latest release: https://github.com/Turtuvshin690/two-player-games/releases/latest

Download `two-player-games.apk`, tap it, and allow "install unknown apps" for your browser if prompted.

## How it is built

GitHub Actions builds the APK on every push to main, and publishes it as a Release asset on every `v*` tag. No local Android SDK needed.
