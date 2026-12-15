// code by jph
package ch.alpine.curios.midi;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Receiver;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.tensor.Unprotect;
import ch.alpine.tensor.ext.HomeDirectory;

enum MidiPlaySequenceDemo {
  ;
  static void main() throws Exception {
    MidiDevice midiDevice = null;
    for (Info info : MidiDevices.getList(MidiPutPredicate.INSTANCE, 100)) {
      if (info.getName().matches(YamahaOnLinux.MIDI_PUT)) {
        midiDevice = MidiSystem.getMidiDevice(info);
        break;
      }
    }
    if (Objects.isNull(midiDevice)) {
      System.err.println("not found.");
      return;
    }
    Receiver receiver = midiDevice.getReceiver();
    if (!midiDevice.isOpen())
      midiDevice.open();
    Sequencer sequencer = MidiSystem.getSequencer(false);
    sequencer.getTransmitter().setReceiver(receiver);
    sequencer.open();
    if (!sequencer.isOpen())
      throw new RuntimeException("sequencer not open");
    Path file = Unprotect.resourcePath("mid/bwv1086.mid");
    file = HomeDirectory.Downloads.resolve("aw2.mid");
    Sequence sequence = null;
    try (InputStream inputStream = Files.newInputStream(file)) {
      sequence = MidiSystem.getSequence(inputStream);
    }
    sequencer.setSequence(sequence);
    sequencer.start();
    Thread.sleep(500_000);
    sequencer.stop();
    System.out.println("sequencer.stop ok");
    sequencer.close();
    System.out.println("sequencer.close ok"); // THIS IS IMPORTANT!
    receiver.close();
    System.out.println("receiver.close ok");
    midiDevice.close();
    System.out.println("midiDevice.close ok");
  }
}
