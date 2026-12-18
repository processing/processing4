package processing.webgpu;

import processing.core.PBuffer;

public class PBufferWebGPU extends PBuffer {

    private long id;

    PBufferWebGPU(int size) {
        super(size);
        id = PWebGPU.bufferCreate(size);
    }

    PBufferWebGPU(byte[] data) {
        super(data);
        id = PWebGPU.bufferCreateWithData(data);
    }

    PBufferWebGPU(float[] data) {
        super(data);
        id = PWebGPU.bufferCreateWithData(this.data);
    }

    PBufferWebGPU(int[] data) {
        super(data);
        id = PWebGPU.bufferCreateWithData(this.data);
    }

    public long getId() {
        return id;
    }

    @Override
    public void loadData() {
        PWebGPU.bufferRead(id, data);
        modified = false;
    }

    @Override
    public void updateData() {
        PWebGPU.bufferWrite(id, data);
        modified = false;
    }

    @Override
    public void dispose() {
        if (id != 0) {
            PWebGPU.bufferDestroy(id);
            id = 0;
        }
    }
}
