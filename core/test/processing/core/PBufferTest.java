package processing.core;

import org.junit.Assert;
import org.junit.Test;

public class PBufferTest {

  static class CpuBuffer extends PBuffer {
    CpuBuffer(int size) { super(size); }
    CpuBuffer(byte[] data) { super(data); }
    CpuBuffer(float[] data) { super(data); }
    CpuBuffer(int[] data) { super(data); }
    @Override public void loadData() { }
    @Override public void updateData() { modified = false; }
    @Override public void dispose() { }
  }

  @Test
  public void testSize() {
    Assert.assertEquals(64, new CpuBuffer(64).size());
    Assert.assertEquals(12, new CpuBuffer(new float[3]).size());
    Assert.assertEquals(8, new CpuBuffer(new int[2]).size());
    Assert.assertEquals(5, new CpuBuffer(new byte[5]).size());
  }

  @Test
  public void testFloatData() {
    PBuffer buf = new CpuBuffer(new float[] { 1.5f, -2.25f, Float.MAX_VALUE });
    Assert.assertEquals(1.5f, buf.getFloat(0), 0);
    Assert.assertEquals(-2.25f, buf.getFloat(1), 0);
    Assert.assertEquals(Float.MAX_VALUE, buf.getFloat(2), 0);
    Assert.assertFalse(buf.isModified());
  }

  @Test
  public void testIntData() {
    PBuffer buf = new CpuBuffer(new int[] { 0, -1, 0x12345678, Integer.MIN_VALUE });
    Assert.assertEquals(0, buf.getInt(0));
    Assert.assertEquals(-1, buf.getInt(1));
    Assert.assertEquals(0x12345678, buf.getInt(2));
    Assert.assertEquals(Integer.MIN_VALUE, buf.getInt(3));
  }

  @Test
  public void testLittleEndian() {
    PBuffer buf = new CpuBuffer(4);
    buf.setInt(0, 0x0A0B0C0D);
    Assert.assertArrayEquals(new byte[] { 0x0D, 0x0C, 0x0B, 0x0A }, buf.data);

    buf.setFloat(0, 1.0f);
    Assert.assertArrayEquals(new byte[] { 0x00, 0x00, (byte) 0x80, 0x3F }, buf.data);
  }

  @Test
  public void testSetMarksModified() {
    PBuffer buf = new CpuBuffer(8);
    Assert.assertFalse(buf.isModified());
    buf.setFloat(1, 3.0f);
    Assert.assertTrue(buf.isModified());
    Assert.assertEquals(3.0f, buf.getFloat(1), 0);
    Assert.assertEquals(0, buf.getInt(0));
    buf.updateData();
    Assert.assertFalse(buf.isModified());
  }

  @Test
  public void testRawBytes() {
    PBuffer buf = new CpuBuffer(new byte[] { 1, 0, 0, 0, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF });
    Assert.assertEquals(1, buf.getInt(0));
    Assert.assertEquals(-1, buf.getInt(1));
  }

  @Test(expected = ArrayIndexOutOfBoundsException.class)
  public void testOutOfBounds() {
    new CpuBuffer(4).getFloat(1);
  }
}
