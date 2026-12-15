// code by jph
package ch.alpine.curios.midi;

import java.awt.Container;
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
import javax.swing.JLabel;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.tensor.ext.HomeDirectory;

@ReflectionMarker
class MidiPlaySequenceDemo implements ManipulateProvider {
  public Path path = HomeDirectory.Downloads.resolve("");
  public transient Fuse play = Fuse.init();
  MidiDevice midiDevice = null;
  Receiver receiver = null;

  public MidiPlaySequenceDemo() {
    try {
      for (Info info : MidiDevices.getList(MidiPutPredicate.INSTANCE, 100)) {
        if (YamahaOnLinux.MIDI_PUT.check(info)) {
          midiDevice = MidiSystem.getMidiDevice(info);
          break;
        }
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

  Sequencer sequencer;

  @Override
  public Container getContainer() {
    if (play.getAndClear()) {
      if (Objects.isNull(sequencer)) {
        try {
          sequencer = MidiSystem.getSequencer(false);
          sequencer.getTransmitter().setReceiver(receiver);
          sequencer.open();
          if (!sequencer.isOpen())
            throw new RuntimeException("sequencer not open");
          Sequence sequence = null;
          try (InputStream inputStream = Files.newInputStream(path)) {
            sequence = MidiSystem.getSequence(inputStream);
          }
          sequencer.setSequence(sequence);
          sequencer.start();
        } catch (Exception e) {
          e.printStackTrace();
        }
      } else {
        sequencer.stop();
        System.out.println("sequencer.stop ok");
        sequencer.close();
        System.out.println("sequencer.close ok"); // THIS IS IMPORTANT!
        sequencer = null;
      }
    }
    return new JLabel();
  }

  @Override
  public void windowClosed() {
    receiver.close();
    System.out.println("receiver.close ok");
    midiDevice.close();
    System.out.println("midiDevice.close ok");
  }

  static void main() throws Exception {
    new MidiPlaySequenceDemo().runStandalone();
  }
}
