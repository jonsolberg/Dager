# Dager

A living picture for your screen: a lake under the real sun, moon and weather, where people settle and change the land from the last Ice Age to today, and a little beyond. Play music, and the lake ripples to the bass, the reeds sway and the stars twinkle.

![Six of the 25 ages, from melting ice to a guess at the future](docs/ages.webp)
![Northern lights over the lake](docs/night.webp)
![A rainbow after a shower](docs/rainbow.webp)

## Use

**[Open Dager](https://jonsolberg.github.io/Dager/)** in Chrome, Edge or Firefox, on a computer or phone. Or download [`index.html`](index.html) and open it from disk.

- **Watch the history** runs all 25 ages in about six minutes. **Watch a day** runs 24 hours in one.
- **Tap** something in the picture to see what it is.
- **Music moves the picture.** Bass makes waves and rings on the water, the middle notes sway the reeds, and the high notes make the stars and water glitter. At night, music from the computer, a file or the built-in tune also brings out northern lights, coloured by its harmony.
- **To let Dager hear it,** press **Microphone**, **Computer sound**, **Music file** or **Built-in tune**. Sound is only measured, never recorded or sent. Without it, the picture still follows the sun, the weather and the ages.
- **Computer sound** is for music playing in another tab, such as YouTube or Spotify. The browser calls this sharing your screen, but nothing is shown or sent to anyone. Pick the tab with the music and turn on “Also share audio”. Needs Chrome or Edge.
- **Settings:** age, pace, place, time and weather, sounds of the place, and birthdays and other special days, when the house gets lanterns and, if you like, fireworks.

## What you see

- **25 ages**, from the ice drawing back to two guesses about the future. It starts with the ice the first time you open Dager, and goes on even while Dager is closed. The whole history takes a month, or a day, a week or a year. Then it begins again. **Restart the history** in Settings takes you back to the ice.
- **No two runs alike.** Chance decides colours, trees, animals, small things around the house and who comes by.
- **Traces.** Houses are built up piece by piece, and old hearths, walls and chimneys sink slowly into the grass.
- **Real weather**, with thunder, and rainbows opposite the sun.
- **Real northern lights**, on dark, clear nights when they are strong enough to be seen from your place. In southern Sweden that is rare. Choose **Northern lights** under **Weather** to see them any night.

The buildings follow what has been found in western Sweden. Details are simplified, and what stood above ground in the oldest houses is always a reconstruction.

## Windows wallpaper

1. Install [Lively Wallpaper](https://github.com/rocksdanister/lively) (free).
2. Download [Dager-Lively.zip](https://jonsolberg.github.io/Dager/Dager-Lively.zip) and drag it into Lively's window. Don't unzip it.
3. Click Dager in the library to set it as the background.
4. Open **Customise** on the wallpaper to choose the age and pace, and to set your latitude and longitude, the weather, birthdays and special days, the sounds of the place and the reaction to sound.

It moves to whatever the PC plays; no microphone is needed.

## Ubuntu wallpaper

1. Install [Hidamari](https://github.com/jeffshee/hidamari) (free):
   ```
   sudo apt install flatpak
   flatpak remote-add --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo
   flatpak install flathub io.github.jeffshee.Hidamari
   flatpak run io.github.jeffshee.Hidamari
   ```
2. Choose **Web Page** and enter this address, with your own latitude and longitude:
   `https://jonsolberg.github.io/Dager/?wallpaper&lat=57.7&lon=12`

Light, seasons and weather follow your place. Don't count on it moving to music here. If the history starts over when you restart the computer, add a start date to the address, such as `&start=2027-01-01`.

## Other screens

Add options to the address for a wall screen or another wallpaper app:
`https://jonsolberg.github.io/Dager/?wallpaper&awake&mic&lat=57.7&lon=12`

- `wallpaper` hides the buttons
- `awake` keeps the screen on
- `mic` starts the microphone
- `lat` and `lon` set the place
- `weather` is `auto`, `clear`, `cloud`, `rain`, `snow`, `fog`, `showers`, `thunder` or `aurora`
- `age` is `auto`, `ice`, `tundra`, `forest`, `camp`, `hut`, `farmers`, `late`, `bronze`, `iron`, `hall`, `viking`, `medieval`, `plague`, `croft`, `long`, `red`, `farm`, `own`, `funkis`, `fifties`, `villa`, `nineties`, `today`, `warm` or `quiet`
- `pace` is `day`, `week`, `month` or `year`
- `start` is the date the history began, such as `2027-01-01`. Use the same date on several screens to keep them together
- `seed` is a number, to see the same run again
- `sounds` turns on the sounds of the place, from `0` to `1`
- `days` is birthdays and special days, such as `06-12 Mum’s birthday; 12-31 New Year!`, where `!` gives fireworks

## Credits

Weather data by [Open-Meteo](https://open-meteo.com/) (CC BY 4.0). Northern lights from the [NOAA Space Weather Prediction Center](https://www.swpc.noaa.gov/).

## Support

Dager is free, open source and has no ads. If you find it useful, you can
[support me on Ko-fi](https://ko-fi.com/jonsolberg) ❤️

[![Support me on Ko-fi](https://img.shields.io/badge/Ko--fi-support%20me-FF5E5B?logo=ko-fi&logoColor=white)](https://ko-fi.com/jonsolberg)

## License

Copyright © 2026 Jon Solberg

This program is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, either version 3 of the
License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
[GNU General Public License](LICENSE) for more details.
