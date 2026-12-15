// code by jph1ec
package ch.alpine.curios.speed;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.Showable;
import ch.alpine.bridge.fig.plt.ListLinePlot;
import ch.alpine.bridge.math.SI;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.io.DecimalForm;
import ch.alpine.tensor.qty.Quantity;
import ch.alpine.tensor.qty.Timing;
import ch.alpine.tensor.red.Total;

enum StaticHelper {
  ;
  public static Show runAndShow(ComputeContest computeContest, Scalar timeout) {
    int initialCapacity = 10000;
    Tensor t_ser = Tensors.reserve(initialCapacity);
    Tensor t_par = Tensors.reserve(initialCapacity);
    int count = 1;
    Timing[] t_arr = new Timing[2];
    Object[] objts = new Object[2];
    Scalar total = Quantity.of(0.0, "s");
    do {
      List<Supplier<?>> list = computeContest.list(count);
      List<Integer> order = ThreadLocalRandom.current().nextBoolean() //
          ? List.of(0, 1)
          : List.of(1, 0);
      for (Integer fi : order) {
        int i = fi;
        t_arr[i] = Timing.started();
        objts[i] = list.get(i).get();
        t_arr[i].stop();
      }
      boolean validate = computeContest.validate(objts[0], objts[1]);
      if (!validate)
        System.err.println("not equal: " + count);
      Scalar n = RealScalar.of(count);
      total = total.add(t_arr[0].seconds());
      total = total.add(t_arr[1].seconds());
      t_ser.append(Tensors.of(n, t_arr[0].seconds()));
      t_par.append(Tensors.of(n, t_arr[1].seconds()));
      ++count;
    } while (Scalars.lessThan(total, timeout) //
        && t_ser.length() < initialCapacity);
    Show show = new Show();
    Showable s1;
    Showable s2;
    s1 = show.add(ListLinePlot.of(t_ser));
    s2 = show.add(ListLinePlot.of(t_par));
    Scalar t1 = Total.ofVector(t_ser.get(Tensor.ALL, 1));
    Scalar t2 = Total.ofVector(t_par.get(Tensor.ALL, 1));
    String[] labels = computeContest.labels();
    s1.setLabel(labels[0]);
    s2.setLabel(labels[1]);
    {
      Scalar rat1 = SI.PERCENT.unitConvert(t1.divide(t2));
      Scalar rat2 = SI.PERCENT.unitConvert(t2.divide(t1));
      show.setShowLabel(computeContest.toString() + " " + rat1.maps(DecimalForm._2) + " " + rat2.maps(DecimalForm._2));
    }
    return show;
  }
}
