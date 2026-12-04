package net.princesssj.firstmod.multiblock;

/** Implemented by every block that can be part of the energy matrix. */
public interface MatrixPart {
    MatrixPartType getMatrixPartType();
}
