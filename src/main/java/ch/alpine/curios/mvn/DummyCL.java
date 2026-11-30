// code by jph
package ch.alpine.curios.mvn;

import org.apache.maven.plugin.surefire.log.api.ConsoleLogger;

public enum DummyCL implements ConsoleLogger {
  INSTANCE;

  @Override
  public boolean isDebugEnabled() {
    return false;
  }

  @Override
  public void debug(String message) {
  }

  @Override
  public boolean isInfoEnabled() {
    return false;
  }

  @Override
  public void info(String message) {
  }

  @Override
  public boolean isWarnEnabled() {
    return false;
  }

  @Override
  public void warning(String message) {
  }

  @Override
  public boolean isErrorEnabled() {
    return false;
  }

  @Override
  public void error(String message) {
  }

  @Override
  public void error(String message, Throwable t) {
  }

  @Override
  public void error(Throwable t) {
  }
}
