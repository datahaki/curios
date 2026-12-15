// code by jph
package ch.alpine.curios.midi;

import java.awt.Container;
import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Receiver;
import javax.sound.midi.ShortMessage;
import javax.swing.JLabel;

import ch.alpine.bridge.midi.Midi;
import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class DrumKitDemo implements ManipulateProvider {
  public final DrumKitParam singleTone = new DrumKitParam();
  public Boolean play = false;
  boolean last = false;
  MidiDevice midiDevice = null;
  Receiver receiver = null;

  public DrumKitDemo() {
    try {
      for (Info info : MidiDevices.getList(MidiPutPredicate.INSTANCE, 100)) {
        if (YamahaOnLinux.MIDI_PUT.check(info))
          midiDevice = MidiSystem.getMidiDevice(info);
      }
      if (Objects.isNull(midiDevice)) {
        System.err.println("not found.");
        return;
      }
      receiver = midiDevice.getReceiver();
      if (!midiDevice.isOpen())
        midiDevice.open();
    } catch (Exception exception) {
      throw new RuntimeException(exception);
    }
  }

  @Override
  public Container getContainer() {
    if (last != play) {
      last = play;
      try {
        int channel = Midi.DRUMKIT_CHANNEL;
        int pitch = singleTone.drumKit.pitch();
        int vel = singleTone.vel.intValue();
        if (play)
          receiver.send(new ShortMessage(ShortMessage.NOTE_ON, channel, pitch, vel), -1);
        else
          receiver.send(new ShortMessage(ShortMessage.NOTE_OFF, channel, pitch, vel), -1);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
    return new JLabel();
  }

  static void main() {
    new DrumKitDemo().runStandalone();
  }
}
