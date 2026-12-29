// code by jph
package ch.alpine.curios.geo;

import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.sophis.api.GeoPosition;
import ch.alpine.sophus.hs.s.SnManifold;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.TensorMap;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.AdjacentReduce;
import ch.alpine.tensor.alg.Drop;
import ch.alpine.tensor.api.TensorUnaryOperator;
import ch.alpine.tensor.red.Total;

@ReflectionMarker
public class GeoPath {
  public Tensor pathSeq = Tensors.empty();

  public boolean isEmpty() {
    return Tensors.isEmpty(pathSeq);
  }

  public void dropTail() {
    if (Tensors.nonEmpty(pathSeq))
      pathSeq = Drop.TAIL.of(pathSeq, 1);
  }

  /** GeoLength
   * 
   * @return */
  public Scalar length() {
    TensorUnaryOperator tuo = GeoPosition::of;
    Tensor tensor = TensorMap.of(tuo, pathSeq);
    SnManifold snManifold = SnManifold.INSTANCE;
    AdjacentReduce adjacentReduce = //
        new AdjacentReduce((p, q) -> snManifold.bilinearForm(p).norm(snManifold.tangentSpace(p).log(q)));
    Tensor parts = adjacentReduce.apply(tensor);
    return Total.ofVector(parts).multiply(GeoPosition.EARTH_RADIUS);
  }

  public Scalar area() {
    // TODO
    return null;
  }
}
