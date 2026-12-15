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

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;

@ReflectionMarker
class MidiOnOff implements ManipulateProvider {
  public final SingleTone singleTone = new SingleTone();
  public Boolean play = false;
  MidiDevice midiDevice = null;
  Receiver receiver = null;

  public MidiOnOff() {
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
        int channel = singleTone.channel;
        receiver.send(new ShortMessage(ShortMessage.PROGRAM_CHANGE, channel, //
            singleTone.instrumentSelection.midiInstrument.ordinal(), 0), -1);
        // select piano
        int pitch = singleTone.pitch.intValue();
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

  boolean last = false;

  static void main() {
    new MidiOnOff().runStandalone();
  }
}
