package mx.att.digital.api.tmf632.errors;

public class TmfError {
  private String code;
  private String reason;
  private String message;
  private int status;

  public TmfError() {}
  public TmfError(String code, String reason, String message, int status) {
    this.code = code; this.reason = reason; this.message = message; this.status = status;
  }
  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public int getStatus() { return status; }
  public void setStatus(int status) { this.status = status; }
}
