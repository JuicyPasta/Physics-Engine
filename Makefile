# needs a JDK on your PATH (javac + java)
SRC := $(wildcard src/*.java)

run: out/Main.class
	java -cp out Main

out/Main.class: $(SRC)
	rm -rf out && mkdir -p out
	javac -d out $(SRC)

# renders the demo offscreen and turns it into docs/demo.gif (needs ffmpeg)
gif: out/Main.class
	rm -rf out/frames
	java -Djava.awt.headless=true -cp out Main --record out/frames 200
	mkdir -p docs
	ffmpeg -y -loglevel error -framerate 15 -i out/frames/frame%04d.png \
		-vf "split[a][b];[a]palettegen=max_colors=64:stats_mode=diff[p];[b][p]paletteuse=dither=none:diff_mode=rectangle" \
		-loop 0 docs/demo.gif

clean:
	rm -rf out

.PHONY: run gif clean
