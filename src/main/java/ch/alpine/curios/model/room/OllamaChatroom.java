// code by jph
package ch.alpine.curios.model.room;

import java.awt.Container;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import ch.alpine.bridge.io.AnsiColor;
import ch.alpine.bridge.pro.ManipulateProvider;
import ch.alpine.bridge.ref.ann.FieldInitCollapsed;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.bridge.util.Text;
import ch.alpine.curios.model.OptModel;

@ReflectionMarker
class OllamaChatroom implements ManipulateProvider, Runnable {
  @FieldInitCollapsed
  public final OptModel optModel = new OptModel();
  public final OllamaAgent agent1 = new OllamaAgent();
  public final OllamaAgent agent2 = new OllamaAgent();
  public final OllamaAgent listen = new OllamaAgent();
  public Text start = new Text("Hello there!");
  public transient Fuse fuse = Fuse.init();
  private volatile boolean running = false;
  private final JTextArea jTextArea = new JTextArea();
  private final JScrollPane jScrollPane = new JScrollPane(jTextArea);

  public OllamaChatroom() {
    jTextArea.setLineWrap(true);
    jTextArea.setWrapStyleWord(true);
    jTextArea.setEditable(false);
  }

  @Override
  public void run() {
    running = true;
    if (!start.toString().isEmpty()) {
      String pong = start.toString();
      IO.println(AnsiColor.BLUE.wrap(pong));
      try {
        while (!fuse.getAndClear()) {
          String ping = agent2.reply(optModel.chatRequest(), pong);
          IO.println(AnsiColor.GREEN.wrap(ping));
          pong = agent1.reply(optModel.chatRequest(), ping);
          IO.println(AnsiColor.BLUE.wrap(pong));
          {
            String summary = listen.reply(optModel.chatRequest(), //
                "Agent 1 said: " + ping, //
                "Agent 2 said: " + pong);
            jTextArea.setText(summary);
            jScrollPane.getViewport().revalidate();
            IO.println(AnsiColor.RED.wrap(summary));
          }
        }
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    running = false;
  }

  @Override
  public Container getContainer() {
    if (!running && fuse.getAndClear())
      new Thread(this).start();
    return jScrollPane;
  }

  @Override
  public void windowClosed() {
    fuse.trigger();
  }

  static void main() {
    new OllamaChatroom().runStandalone();
  }
}
