# Dager

A living picture for your screen: a lake under the real sun, moon and weather, where people settle and change the land from the last Ice Age to today, and a little beyond. It listens to music, and the water, lights and colours answer.

![Six of the 25 ages: melting ice, a Stone Age hut, an Iron Age hall, a farm abandoned after the Black Death, a farmhouse and a white modernist house](docs/ages.webp)
![Dager at sunset](docs/sunset.webp)
![Dager on a winter night, with music](docs/night.webp)

## Use

**[Open Dager](https://jonsolberg.github.io/Dager/)** in Chrome, Edge or Firefox, on a computer or phone. Or download [`index.html`](index.html) and open it from disk.

- **Sound:** microphone, computer sound, a music file or the built-in tune. Sound is only measured, never recorded or sent.
- **Watch the history** runs all 25 ages in about six minutes.
- **Watch a day** runs 24 hours in a minute.
- **Tap** something in the picture to see what it is.
- **Settings:** age, pace, place, date, time and weather, sounds of the place, and your own dates with lanterns and fireworks.

## The ages

It starts with the ice drawing back. Reindeer hunters pass over the bare land, the forest grows, and someone fells a few trees, lights a fire and puts up a tent. It goes on from there to a house with solar panels, and then two ages that are only guesses. The change is slow: a month for the whole history, starting over on the 1st. Choose a day, a week or a year instead, or stay in one age.

No two runs are alike. Chance decides the colours, trees, animals and stones, which small things stand around the house, and who comes by: a moose, a longship, a steamer or a robot mower. Some things only turn up at midsummer, at Christmas or in snow. You see the houses being built, and what one age leaves behind, such as an old hearth or a chimney, stays and sinks into the grass.

Thunder, showers and northern lights come when they are real where you are. Rainbows stand where they should, opposite the sun.

The buildings follow what has been found in western Sweden: skin tents, sunken huts, longhouses for nearly five thousand years, log houses with turf roofs, the red cottage, the west Swedish double house and the homes of the 20th century. After the Black Death the farm lies empty and the forest comes back. The trees follow too: birch and pine first, then oak and lime, and spruce only in the last thousand years. Details are simplified, and what stood above ground in the oldest houses is always a reconstruction.

## Windows wallpaper

1. Install [Lively Wallpaper](https://github.com/rocksdanister/lively) (free).
2. Download [Dager-Lively.zip](https://jonsolberg.github.io/Dager/Dager-Lively.zip) and drag it into Lively's window. Don't unzip it.
3. Click Dager in the library to set it as the background.
4. Open **Customise** on the wallpaper to choose the age and pace, and to set your latitude and longitude, the weather, your own dates, the sounds of the place and how strongly it answers sound.

It follows whatever the PC plays; no microphone is needed.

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

Light, seasons and weather follow your place. Don't count on it answering sound here.

## Android

Open [Dager](https://jonsolberg.github.io/Dager/) in Chrome, set your place under **Settings**, tap **Microphone** if you want it to listen, then **Full screen**. A wallpaper app is in [`android`](android) and being tested. It sets a moving picture, or a still one that follows the light and weather on phones without live wallpapers.

## Other screens

Add options to the address for a wall screen or another wallpaper app:
`https://jonsolberg.github.io/Dager/?wallpaper&awake&mic&lat=57.7&lon=12`

- `wallpaper` hides the buttons
- `awake` keeps the screen on
- `mic` starts the microphone
- `lat` and `lon` set the place
- `weather` is `auto`, `clear`, `cloud`, `rain`, `snow`, `fog`, `showers` or `thunder`
- `age` is `auto`, `ice`, `tundra`, `forest`, `camp`, `hut`, `farmers`, `late`, `bronze`, `iron`, `hall`, `viking`, `medieval`, `plague`, `croft`, `long`, `red`, `farm`, `own`, `funkis`, `fifties`, `villa`, `nineties`, `today`, `warm` or `quiet`
- `pace` is `day`, `week`, `month` or `year`
- `seed` is a number, to see the same run again
- `sounds` turns on the sounds of the place, from `0` to `1`
- `days` is your own dates, such as `06-12 Anna; 12-31 New Year!`, where `!` gives fireworks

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
