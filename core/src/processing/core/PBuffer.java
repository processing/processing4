package processing.core;

public abstract class PBuffer {

  public byte[] data;

  protected boolean modified;

  protected PBuffer(int size) {
    data = new byte[size];
  }

  protected PBuffer(byte[] data) {
    this.data = data;
  }

  protected PBuffer(float[] values) {
    this(values.length * 4);
    for (int i = 0; i < values.length; i++) {
      putInt(i, Float.floatToRawIntBits(values[i]));
    }
  }

  protected PBuffer(int[] values) {
    this(values.length * 4);
    for (int i = 0; i < values.length; i++) {
      putInt(i, values[i]);
    }
  }

  public int size() {
    return data.length;
  }

  public abstract void loadData();

  public abstract void updateData();

  public abstract void dispose();

  public boolean isModified() {
    return modified;
  }

  public void setModified() {
    modified = true;
  }

  public void setModified(boolean m) {
    modified = m;
  }

  public int getInt(int index) {
    int o = index * 4;
    return (data[o] & 0xFF) |
           (data[o + 1] & 0xFF) << 8 |
           (data[o + 2] & 0xFF) << 16 |
           (data[o + 3] & 0xFF) << 24;
  }

  public void setInt(int index, int value) {
    putInt(index, value);
    modified = true;
  }

  public float getFloat(int index) {
    return Float.intBitsToFloat(getInt(index));
  }

  public void setFloat(int index, float value) {
    setInt(index, Float.floatToRawIntBits(value));
  }

  private void putInt(int index, int value) {
    int o = index * 4;
    data[o] = (byte) value;
    data[o + 1] = (byte) (value >>> 8);
    data[o + 2] = (byte) (value >>> 16);
    data[o + 3] = (byte) (value >>> 24);
  }
}
