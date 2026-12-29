package dev.feks.allfixmod.display;

public interface AllFixFlapDisplayAccess {
    int MAX_LINES = 64;

    int allfix$getRgb(int line);

    int allfix$getFontSize(int line);

    void allfix$setRgb(int line, int rgb);

    void allfix$setFontSize(int line, int fontSize);
}
