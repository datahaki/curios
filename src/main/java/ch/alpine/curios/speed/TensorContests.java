// code by jph
package ch.alpine.curios.speed;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import ch.alpine.tensor.Parallelize;
import ch.alpine.tensor.RealScalar;
import ch.alpine.tensor.Tensor;
import ch.alpine.tensor.Tensors;
import ch.alpine.tensor.alg.Transpose;
import ch.alpine.tensor.lie.Symmetrize;
import ch.alpine.tensor.mat.MatrixDotTranspose;
import ch.alpine.tensor.mat.Tolerance;
import ch.alpine.tensor.mat.TransposeMatrixDot;
import ch.alpine.tensor.mat.ev.Eigensystem;
import ch.alpine.tensor.mat.ev.RealEigensystem;
import ch.alpine.tensor.mat.ex.MatrixExp;
import ch.alpine.tensor.mat.ex.MatrixLog;
import ch.alpine.tensor.mat.gr.InfluenceMatrix;
import ch.alpine.tensor.mat.gr.Mahalanobis;
import ch.alpine.tensor.mat.pi.PseudoInverse;
import ch.alpine.tensor.mat.qr.GramSchmidt;
import ch.alpine.tensor.mat.qr.QRDecomposition;
import ch.alpine.tensor.mat.re.Inverse;
import ch.alpine.tensor.num.Pi;
import ch.alpine.tensor.pdf.Distribution;
import ch.alpine.tensor.pdf.RandomVariate;
import ch.alpine.tensor.pdf.c.NormalDistribution;
import ch.alpine.tensor.pdf.c.UniformDistribution;
import ch.alpine.tensor.sca.Chop;
import ch.alpine.tensor.sca.Clips;
import ch.alpine.tensor.sca.N;

enum TensorContests implements ComputeContest {
  PREALLOCATE {
    @Override
    public String[] labels() {
      return new String[] { "dynamic", "prealloc" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      int size = 10 * n;
      return List.of( //
          () -> Tensor.of(Stream.generate(() -> Pi.VALUE).limit(size)), //
          () -> Tensor.of(Stream.generate(() -> Pi.VALUE).limit(size), size));
    }
  },
  T_M_DOT {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "T[a].b", "TMD[a,b]" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      Tensor b = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> Transpose.of(a).dot(b), //
          () -> TransposeMatrixDot.of(a, b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Tolerance.CHOP.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  M_DOT_T {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "a.T[b]", "MDT[a,b]" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      Tensor b = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> a.dot(Transpose.of(b)), //
          () -> MatrixDotTranspose.of(a, b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Tolerance.CHOP.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  MAT_MAT {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "serial", "parallel" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      Tensor b = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> a.dot(b), //
          () -> Parallelize.dot(a, b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._08.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  MAT_VEC {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "serial", "parallel" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      Tensor b = RandomVariate.of(distribution, n);
      return List.of( //
          () -> a.dot(b), //
          () -> Parallelize.dot(a, b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._08.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  VEC_MAT {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "serial", "parallel" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n);
      Tensor b = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> a.dot(b), //
          () -> Parallelize.dot(a, b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._08.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  VEC_VEC {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "serial", "parallel" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n);
      Tensor b = RandomVariate.of(distribution, n);
      return List.of( //
          () -> a.dot(b), //
          () -> Parallelize.dot(a, b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._08.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  ADD_MUL {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "add self", "mul 2" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> a.add(a), //
          () -> a.multiply(RealScalar.of(2.0)));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._08.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  LIST_STREAM {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "stream", "list" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor[] tensors = RandomVariate.of(distribution, n, 2).stream().toArray(Tensor[]::new);
      return List.of( //
          () -> Tensors.byRef(tensors), //
          () -> Tensor.wrap(tensors));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._08.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  QR_GS {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "qr", "gs" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> QRDecomposition.of(a), //
          () -> GramSchmidt.of(a));
    }
  },
  INV_PINV {
    final Distribution distribution = UniformDistribution.of(Clips.absoluteOne());

    @Override
    public String[] labels() {
      return new String[] { "inv", "pinv" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      return List.of( //
          () -> Inverse.of(a), //
          () -> PseudoInverse.of(a));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._04.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  DECIMAL_INV {
    final Distribution districimals = UniformDistribution.unit(30);

    @Override
    public String[] labels() {
      return new String[] { "inv", "decimal inv" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor b = RandomVariate.of(districimals, n, n);
      Tensor a = b.maps(N.DOUBLE);
      return List.of( //
          () -> Inverse.of(a), //
          () -> Inverse.of(b));
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._04.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  INF_MAH {
    final Distribution distribution = NormalDistribution.standard();

    @Override
    public String[] labels() {
      return new String[] { "influence", "mahalanobis" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, Math.max(1, n / 2 - 3));
      return List.of( //
          () -> InfluenceMatrix.of(a).matrix(), //
          () -> new Mahalanobis(a).matrix());
    }

    @Override
    public boolean validate(Object... objects) {
      return Chop._04.isClose((Tensor) objects[0], (Tensor) objects[1]);
    }
  },
  EIGSYS {
    final Distribution distribution = NormalDistribution.of(1, 4);

    @Override
    public String[] labels() {
      return new String[] { "sym", "real" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = Symmetrize.of(RandomVariate.of(distribution, n, n));
      return List.of( //
          () -> Eigensystem.ofSymmetric(a), //
          () -> RealEigensystem.of(a));
    }
  },
  EXP_LOG {
    final Distribution distribution = NormalDistribution.of(0, 0.01);

    @Override
    public String[] labels() {
      return new String[] { "exp", "log" };
    }

    @Override
    public List<Supplier<?>> list(int n) {
      Tensor a = RandomVariate.of(distribution, n, n);
      Tensor exp = MatrixExp.of(a);
      return List.of( //
          () -> MatrixExp.of(a), //
          () -> MatrixLog.of(exp));
    }
  },
  // SQR_POW("sqr", "pow") {
  // @Override
  // void runTrials(int n, Timing s_ser, Timing s_par) {
  // Distribution distribution = NormalDistribution.of(0, 0.01);
  // Tensor a = IdentityMatrix.inplaceAdd(RandomVariate.of(distribution, n, n));
  // a = a.dot(a);
  // s_ser.start();
  // MatrixSqrt.of(a);
  // s_ser.stop();
  // s_par.start();
  // MatrixPower.of(a, 0.6);
  // s_par.stop();
  // }
  // },
  // INTERP1("at", "get") {
  // @Override
  // void runTrials(int n, Timing s_ser, Timing s_par) {
  // Tensor tensor = RandomVariate.of(UniformDistribution.unit(), 30, 3);
  // LinearInterpolation linearInterpolation = //
  // (LinearInterpolation) LinearInterpolation.of(tensor);
  // s_ser.start();
  // {
  // Scalar a = DoubleScalar.of(4.123);
  // for (int index = 0; index < 50000; ++index)
  // linearInterpolation.at(a);
  // }
  // s_ser.stop();
  // s_par.start();
  // {
  // Tensor b = Tensors.vector(4.123);
  // for (int index = 0; index < 50000; ++index)
  // linearInterpolation.get(b);
  // }
  // s_par.stop();
  // }
  // },;
  // SLV_INV("LinearSolve", "Inverse") {
  // @Override
  // void runTrials(int n, Timing s_ser, Timing s_par) {
  // Distribution distribution = UniformDistribution.of(Clips.absoluteOne());
  // Tensor a = RandomVariate.of(distribution, n, n);
  // Tensor b = RandomVariate.of(distribution, n, n);
  // s_ser.start();
  // Tensor cs = LinearSolve.of(a, b);
  // s_ser.stop();
  // s_par.start();
  // Tensor cp = Inverse.of(a).dot(b);
  // s_par.stop();
  // if (!Chop._06.isClose(cs, cp))
  // throw new Throw(cs);
  // }
  // },
}
