// code by jph
package ch.alpine.curios.puzzle;

import java.awt.Color;
import java.util.List;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.fig.plt.ListPlot;
import ch.alpine.bridge.pro.ShowManipulate;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Join;

@ReflectionMarker
class CandidatesShow extends ShowManipulate {
  @ReflectionMarker
  enum BoardPieces {
    UBONGO(UbongoPieces.list()),
    CAESAR(CaesarPieces.list());

    private final List<PuzzlePiece> puzzlePieces;

    BoardPieces(List<PuzzlePiece> list) {
      this.puzzlePieces = list;
    }
  }

  public BoardPieces boardPieces = BoardPieces.CAESAR;

  @Override
  public Show getShow() {
    Show show = new Show();
    Tensor pnts = Tensors.empty();
    int max = boardPieces.puzzlePieces.stream().mapToInt(pp -> pp.count()).sum();
    for (int use = 1; use <= boardPieces.puzzlePieces.size(); ++use) {
      Tensor xy = Tensors.empty();
      for (int count = 2; count <= max; ++count) {
        List<List<PuzzlePiece>> list = Candidates.of(use, count, boardPieces.puzzlePieces);
        if (0 < list.size())
          xy.append(Tensors.vectorInt(count, list.size()));
      }
      show.add(ListLinePlot.of(xy)).setLabel("" + use);
      pnts = Join.of(pnts, xy);
    }
    show.add(ListPlot.of(pnts)).setColor(Color.BLACK);
    show.setShowLabel("Candidates " + boardPieces.name());
    return show;
  }

  static void main() {
    new CandidatesShow().runStandalone();
  }
}
