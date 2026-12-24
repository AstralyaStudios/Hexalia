package net.astralya.hexalia.compat;

public enum HexaliaRecipeGuiLayout {
  MORTAR_AND_PESTLE(112, 24, 61, 4, new int[][] {{2, 4}, {21, 4}, {40, 4}}, 90, 4),
  SMALL_CAULDRON(92, 46, 44, 14, new int[][] {{2, 2}, {22, 2}, {2, 22}, {22, 22}}, 72, 14),
  NATURES_RITUAL(
      142, 96, 77, 23,
      new int[][] {{27, 23}, {7, 3}, {27, 3}, {47, 3}, {7, 23}, {47, 23}, {7, 43}, {27, 43}, {47, 43}},
      109, 23),
  MUTATION(80, 48, 28, 4, new int[][] {{2, 4}}, 57, 4);

  // Slot positions are outer frame coordinates. JEI and REI anchor the item one pixel inward.
  public static final int ENERGY_Y = 68;
  public static final int ENERGY_ICON_X = 4;
  public static final int ENERGY_TEXT_X = 26;
  public static final int ENERGY_FIRST_LINE_Y = 69;
  public static final int ENERGY_SECOND_LINE_Y = 81;
  public static final int MUTATION_HINT_X = 2;
  public static final int MUTATION_HINT_Y = 26;
  public static final int FOCUS_HINT_X = 83;
  public static final int FOCUS_HINT_Y = 3;

  private final int width;
  private final int height;
  private final int arrowX;
  private final int arrowY;
  private final int[][] inputSlots;
  private final int outputX;
  private final int outputY;

  HexaliaRecipeGuiLayout(
      int width, int height, int arrowX, int arrowY, int[][] inputSlots, int outputX, int outputY) {
    this.width = width;
    this.height = height;
    this.arrowX = arrowX;
    this.arrowY = arrowY;
    this.inputSlots = inputSlots;
    this.outputX = outputX;
    this.outputY = outputY;
  }

  public int width() { return width; }
  public int height() { return height; }
  public int arrowX() { return arrowX; }
  public int arrowY() { return arrowY; }
  public int inputX(int index) { return inputSlots[index][0]; }
  public int inputY(int index) { return inputSlots[index][1]; }
  public int inputCount() { return inputSlots.length; }
  public int outputX() { return outputX; }
  public int outputY() { return outputY; }
}
