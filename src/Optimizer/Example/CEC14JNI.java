package Optimizer.Example;

import Optimizer.Parameter.AlgorithmParameters;

public final class CEC14JNI {
  static {
   
	  System.load(AlgorithmParameters.JNIPath);

  }

  private CEC14JNI() {}

  public static native double eval(int funcNum, double[] x);
}
