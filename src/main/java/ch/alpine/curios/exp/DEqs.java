// code by jph
package ch.alpine.curios.exp;

import ch.alpine.sophis.flow.StateSpaceModel;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.api.ScalarUnaryOperator;
import ch.alpine.tensor.sca.exp.Exp;
import ch.alpine.tensor.sca.tri.Cos;
import ch.alpine.tensor.sca.tri.Sin;

enum DEqs implements StateSpaceModel {
  EXP_DECAY {
    @Override
    public Tensor f(Tensor x, Tensor u) {
      return x.negate();
    }

    @Override
    ScalarUnaryOperator exact() {
      return t -> Exp.FUNCTION.apply(t.negate());
    }

    @Override
    Scalar start() {
      return RealScalar.ONE;
    }
  },
  // FIXME
  COS {
    @Override
    public Tensor f(Tensor x, Tensor u) {
      return Cos.FUNCTION.apply((Scalar) x);
    }

    @Override
    ScalarUnaryOperator exact() {
      return t -> Sin.FUNCTION.apply(t);
    }

    @Override
    Scalar start() {
      return RealScalar.ZERO;
    }
  };

  abstract ScalarUnaryOperator exact();

  abstract Scalar start();
}
