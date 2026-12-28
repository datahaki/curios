// code by jph
package ch.alpine.curios.midi;

import javax.sound.midi.MidiDevice.Info;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.get.MidiGetPredicate;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.bridge.pro.VoidProvider;

enum MidiDevicesDemo implements VoidProvider {
  INSTANCE;

  private static void print(Info info) {
    IO.println(" == " + info.getName()); // eX [hw:2,0,0]
    IO.println(" \\- " + info.getDescription()); // ESI MIDIMATE eX, USB MIDI, ESI MIDIMATE eX
    IO.println(" \\- " + info.getVendor());
    IO.println(" \\- " + info.getVersion());
    IO.println();
  }

  @Override
  public Void runStandalone() {
    IO.println("OUT");
    for (Info info : MidiDevices.getList(MidiPutPredicate.INSTANCE, 100)) {
      print(info);
    }
    IO.println("IN");
    for (Info info : MidiDevices.getList(MidiGetPredicate.INSTANCE, 100)) {
      print(info);
    }
    return null;
  }

  static void main() {
    MidiDevicesDemo.INSTANCE.runStandalone();
  }
}
