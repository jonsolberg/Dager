# Dager

A living picture of a lake and the people who live by it, from the Ice Age to today. The sun, moon, seasons and weather are the real ones. Use it in the browser or as a wallpaper.

![Six of the 25 eras, from melting ice to a guess at the future](docs/ages.webp)
![Northern lights over the lake](docs/night.webp)
![A rainbow after a shower](docs/rainbow.webp)

**[Open Dager](https://jonsolberg.github.io/Dager/)** in your browser, on a computer or phone.

## How it works

- **History:** 25 eras, from melting ice to a guess at the future. It takes a month, or a day, a week or a year if you prefer. It goes on while Dager is closed, then starts again with new details. **Watch the history** shows it all in six minutes.
- **Sun and weather:** they follow the real ones. Set your position under **Settings**, or you get the weather in Gothenburg.
- **Sound:** the picture reacts to sound, such as music. Low notes make waves on the lake, middle notes sway the reeds, and high notes make the stars twinkle.
- **Special days:** add birthdays and other days under **Settings**, and the house is lit with lanterns. You can add fireworks.
- **What is that?** Tap things in the picture to read what they are.

The buildings follow finds from western Sweden, but are simplified.

## Let it react to sound

| Button | It reacts to |
|---|---|
| **Microphone** | sound in the room |
| **Computer sound** | sound from another browser tab, such as YouTube. The browser asks to share your screen, because that is its only way to pass on sound. Choose the tab and turn on “Also share audio”. Needs Chrome or Edge. |
| **Music file** | a song you open |
| **Built-in tune** | a simple tune that Dager plays |

Sound is never recorded or sent.

## Windows wallpaper

1. Install [Lively Wallpaper](https://github.com/rocksdanister/lively) (free).
2. Download [Dager-Lively.zip](https://jonsolberg.github.io/Dager/Dager-Lively.zip) and drag it into Lively's window without unzipping it.
3. Click Dager in the library.
4. Set your position and other choices under **Customise**.

It reacts to all sound the computer plays.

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

It may not react to sound there. If the history starts over when you restart the computer, add a start date, such as `&start=2027-01-01`.

## Address options

For wall screens and other wallpaper apps, add options to the address:
`https://jonsolberg.github.io/Dager/?wallpaper&awake&mic&lat=57.7&lon=12`

| Option | What it does |
|---|---|
| `wallpaper` | hides the buttons |
| `awake` | keeps the screen on |
| `mic` | reacts to the microphone |
| `lat`, `lon` | your position |
| `weather` | `auto`, `clear`, `cloud`, `rain`, `snow`, `fog`, `showers`, `thunder` or `aurora` |
| `age` | the era: `auto`, `ice`, `tundra`, `forest`, `camp`, `hut`, `farmers`, `late`, `bronze`, `iron`, `hall`, `viking`, `medieval`, `plague`, `croft`, `long`, `red`, `farm`, `own`, `funkis`, `fifties`, `villa`, `nineties`, `today`, `warm` or `quiet` |
| `pace` | how long the history takes: `day`, `week`, `month` or `year` |
| `start` | when the history began, such as `2027-01-01`. Screens with the same date stay together |
| `seed` | a number that gives the same random details every time |
| `sounds` | background sounds, from `0` to `1` |
| `days` | special days, such as `06-12 Mum’s birthday; 12-31 New Year!`, where `!` adds fireworks |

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
