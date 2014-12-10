v12-physics-turbine
===================
2D physics engine Kyle Rosenthal ([@km3r](https://github.com/km3r)) and I wrote in Java. Circles and regular polygons bounce off each other and the walls (separating axis theorem for the polygons), spin a bit when they get hit, and if you turn on gravity everything pulls on everything else. Every object is a `Piston`. Don't ask.

![demo](docs/demo.gif)

## Running it
Needs a JDK (8 or newer) on your PATH.

```
make
```

* drag to throw a ball, right drag throws a big one
* `1` toggles drawing the gravity field
* `2` toggles gravity
* `s` stops everything
* `l` toggles velocity lines
* `c` clears the balls

`make gif` plays a scripted demo offscreen and saves it as `docs/demo.gif` (needs ffmpeg). That's where the gif above came from.

## Problems:
* ~~Key listener doesn't work~~ it was on the frame but the frame never had focus, works now
* polygons still sink into each other a little when gravity is on
