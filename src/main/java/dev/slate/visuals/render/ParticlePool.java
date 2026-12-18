package dev.slate.visuals.render;

/**
 * Zero-allocation primitive ring buffer for world particles & jump circles.
 * Avoids Vec3d/Object churn in the render loop.
 */
public final class ParticlePool {
    public final int capacity;
    public final float[] x, y, z;
    public final float[] vx, vy, vz;
    public final float[] age, maxAge, size;
    public final int[] color;
    private int cursor = 0;

    public ParticlePool(int capacity) {
        this.capacity = capacity;
        this.x = new float[capacity];
        this.y = new float[capacity];
        this.z = new float[capacity];
        this.vx = new float[capacity];
        this.vy = new float[capacity];
        this.vz = new float[capacity];
        this.age = new float[capacity];
        this.maxAge = new float[capacity];
        this.size = new float[capacity];
        this.color = new int[capacity];
    }

    public void spawn(float px, float py, float pz,
                      float vxp, float vyp, float vzp,
                      float lifeSec, float scale, int argb) {
        int i = cursor;
        cursor = (cursor + 1) % capacity;
        x[i] = px;
        y[i] = py;
        z[i] = pz;
        vx[i] = vxp;
        vy[i] = vyp;
        vz[i] = vzp;
        age[i] = 0.0f;
        maxAge[i] = lifeSec;
        size[i] = scale;
        color[i] = argb;
    }

    public void step(float dt, float gravity, float drag) {
        float damp = (float) Math.pow(drag, dt * 20.0f);
        for (int i = 0; i < capacity; i++) {
            float life = maxAge[i];
            if (life <= 0.0f) continue;
            age[i] += dt;
            if (age[i] >= life) {
                maxAge[i] = 0.0f;
                continue;
            }
            x[i] += vx[i] * dt;
            y[i] += vy[i] * dt;
            z[i] += vz[i] * dt;
            vy[i] -= gravity * dt;
            vx[i] *= damp;
            vz[i] *= damp;
        }
    }

    public void clear() {
        for (int i = 0; i < capacity; i++) {
            maxAge[i] = 0.0f;
        }
        cursor = 0;
    }
}
