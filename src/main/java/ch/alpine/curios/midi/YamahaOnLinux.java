// code by jph
package ch.alpine.curios.midi;

import javax.sound.midi.MidiDevice.Info;

enum YamahaOnLinux {
  MIDI_PUT {
    static final String USB = "eX \\[hw:\\d+,0,0\\]";

    @Override
    public boolean check(Info info) {
      String string = info.getName();
      string.matches(USB);
      return string.equals("VirMIDI [default]");
    }
  },
  MIDI_GET {
    static final String USB = "eX \\[hw:\\d+,0,1\\]";

    @Override
    public boolean check(Info info) {
      String string = info.getName();
      string.matches(USB);
      return string.equals("VirMIDI [default]");
    }
  };

  public abstract boolean check(Info info);
}
