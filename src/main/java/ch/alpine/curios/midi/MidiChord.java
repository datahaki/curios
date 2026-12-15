// code by jph
package ch.alpine.curios.midi;

import java.awt.Font;
import java.util.Objects;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.MidiDevice.Info;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.Receiver;
import javax.sound.midi.ShortMessage;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.MidiInstrument;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.bridge.ref.util.FieldsEditor;
import ch.alpine.bridge.swing.LookAndFeels;

@ReflectionMarker
public class MidiChord {
  public final SingleTone[] singleTone = { new SingleTone(0), new SingleTone(1), new SingleTone(2) };
  public Boolean play = false;

  static void main() throws Exception {
    LookAndFeels.autoDetect();
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.DIALOG_INPUT, Font.PLAIN, 20);
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    FieldsEditorParam.GLOBAL.checkBoxParam.override = true;
    FieldsEditorParam.GLOBAL.checkBoxParam.size = 30;
    // ---
    MidiDevice midiDevice = null;
    for (Info info : MidiDevices.getList(MidiPutPredicate.INSTANCE, 100)) {
      if (info.getName().matches(YamahaOnLinux.MIDI_PUT))
        midiDevice = MidiSystem.getMidiDevice(info);
    }
    if (Objects.isNull(midiDevice)) {
      System.err.println("not found.");
      return;
    }
    Receiver receiver = midiDevice.getReceiver();
    if (!midiDevice.isOpen())
      midiDevice.open();
    // ---
    MidiChord midiOnOff = new MidiChord();
    midiOnOff.singleTone[0].instrumentSelection.midiInstrument = MidiInstrument.GRAND_PIANO;
    midiOnOff.singleTone[1].instrumentSelection.midiInstrument = MidiInstrument.NYLON_GUITAR;
    midiOnOff.singleTone[2].instrumentSelection.midiInstrument = MidiInstrument.VIOLIN;
    DialogFieldsEditor dialogFieldsEditor = DialogFieldsEditor.show(null, midiOnOff, "title");
    FieldsEditor fieldsEditor = dialogFieldsEditor.fieldsEditor();
    Runnable runnable = new Runnable() {
      boolean last = false;

      @Override
      public void run() {
        if (last != midiOnOff.play) {
          last = midiOnOff.play;
          try {
            for (int index = 0; index < midiOnOff.singleTone.length; ++index) {
              SingleTone singleTone = midiOnOff.singleTone[index];
              int channel = singleTone.channel;
              receiver.send(new ShortMessage(ShortMessage.PROGRAM_CHANGE, channel, singleTone.instrumentSelection.midiInstrument.ordinal(), 0), -1); // select
                                                                                                                                                     // piano
              int pitch = singleTone.pitch.intValue();
              int vel = singleTone.vel.intValue();
              if (midiOnOff.play)
                receiver.send(new ShortMessage(ShortMessage.NOTE_ON, channel, pitch, vel), -1);
              else
                receiver.send(new ShortMessage(ShortMessage.NOTE_OFF, channel, pitch, vel), -1);
            }
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        }
      }
    };
    fieldsEditor.addUniversalListener(runnable);
  }
}
