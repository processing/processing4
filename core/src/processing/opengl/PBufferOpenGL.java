package processing.opengl;

import java.nio.ByteBuffer;

import processing.core.PBuffer;
import processing.opengl.PGraphicsOpenGL.GLResourceBuffer;

public class PBufferOpenGL extends PBuffer {

  public int glId;

  protected PGraphicsOpenGL pg;
  protected PGL pgl;
  protected int context;
  private GLResourceBuffer glres;
  private int allocated;

  PBufferOpenGL(PGraphicsOpenGL pg, int size) {
    super(size);
    init(pg);
  }

  PBufferOpenGL(PGraphicsOpenGL pg, byte[] data) {
    super(data);
    init(pg);
  }

  PBufferOpenGL(PGraphicsOpenGL pg, float[] data) {
    super(data);
    init(pg);
  }

  PBufferOpenGL(PGraphicsOpenGL pg, int[] data) {
    super(data);
    init(pg);
  }

  private void init(PGraphicsOpenGL pg) {
    this.pg = pg;
    pgl = pg.pgl;
    create();
    allocate();
  }

  protected void create() {
    context = pgl.getCurrentContext();
    glres = new GLResourceBuffer(this);
  }

  private void allocate() {
    allocated = data.length;
    pgl.bindBuffer(PGL.ARRAY_BUFFER, glId);
    pgl.bufferData(PGL.ARRAY_BUFFER, allocated, PGL.allocateByteBuffer(data), PGL.DYNAMIC_DRAW);
    pgl.bindBuffer(PGL.ARRAY_BUFFER, 0);
    modified = false;
  }

  protected boolean contextIsOutdated() {
    boolean outdated = !pgl.contextIsCurrent(context);
    if (outdated) {
      dispose();
      create();
      allocate();
    }
    return outdated;
  }

  @Override
  public void loadData() {
    if (contextIsOutdated()) {
      return;
    }
    pg.flush();
    if (PGraphicsOpenGL.shaderStorageSupported) {
      pgl.memoryBarrier(PGL.BUFFER_UPDATE_BARRIER_BIT);
    }
    if (data.length != allocated) {
      data = new byte[allocated];
    }
    ByteBuffer out = PGL.allocateDirectByteBuffer(allocated);
    pgl.bindBuffer(PGL.ARRAY_BUFFER, glId);
    pgl.getBufferSubData(PGL.ARRAY_BUFFER, 0, allocated, out);
    pgl.bindBuffer(PGL.ARRAY_BUFFER, 0);
    out.rewind();
    out.get(data, 0, allocated);
    modified = false;
  }

  @Override
  public void updateData() {
    if (contextIsOutdated()) {
      return;
    }
    if (data.length != allocated) {
      allocate();
      return;
    }
    pgl.bindBuffer(PGL.ARRAY_BUFFER, glId);
    pgl.bufferSubData(PGL.ARRAY_BUFFER, 0, allocated, PGL.allocateByteBuffer(data));
    pgl.bindBuffer(PGL.ARRAY_BUFFER, 0);
    modified = false;
  }

  @Override
  public void dispose() {
    if (glres != null) {
      glres.dispose();
      glId = 0;
      glres = null;
    }
  }
}
