package com.kou.wordcrush.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import com.kou.wordcrush.game.GameBoard;
import com.kou.wordcrush.game.LetterTile;
import com.kou.wordcrush.game.Position;
import com.kou.wordcrush.game.power.AreaBombPower;
import com.kou.wordcrush.game.power.ColumnClearPower;
import com.kou.wordcrush.game.power.MegaBombPower;
import com.kou.wordcrush.game.power.RowClearPower;
import com.kou.wordcrush.game.power.SpecialPower;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom View that draws the WordCrush grid AND handles drag-to-select.
 *
 * Outputs: when the user lifts their finger, the View calls
 * onSubmitListener.onSubmit(path) — and the path is a List<Position>.
 *
 * The View knows nothing about GameSession or scoring. Its only jobs:
 *   - render the board
 *   - track the current finger drag
 *   - notify whoever is listening when the drag ends
 */
public class GameBoardView extends View {

    /** Implemented by whoever wants to know when the player submits a word. */
    public interface OnSubmitListener {
        void onSubmit(List<Position> path);
    }

    @Nullable private GameBoard board;
    @Nullable private OnSubmitListener submitListener;

    /** The path of cells currently under the user's finger (live). */
    private final List<Position> selectedPath = new ArrayList<>();

    private final Paint tilePaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint powerPaint    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint powerLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GameBoardView(Context context) {
        super(context);
        init();
    }
    public GameBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    public GameBoardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        tilePaint.setColor(Color.parseColor("#FFE082"));     // unselected: soft yellow
        tilePaint.setStyle(Paint.Style.FILL);

        selectedPaint.setColor(Color.parseColor("#FF8A65")); // selected: warm orange
        selectedPaint.setStyle(Paint.Style.FILL);

        powerPaint.setColor(Color.parseColor("#7E57C2"));    // special tile: purple
        powerPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.BLACK);
        textPaint.setTextAlign(Paint.Align.CENTER);

        powerLabelPaint.setColor(Color.WHITE);
        powerLabelPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setBoard(GameBoard board) {
        this.board = board;
        selectedPath.clear();
        invalidate();
    }

    public void setOnSubmitListener(OnSubmitListener listener) {
        this.submitListener = listener;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Drawing
    // ─────────────────────────────────────────────────────────────────

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (board == null) return;

        int size = board.getSize();
        float cellSize = Math.min(getWidth(), getHeight()) / (float) size;
        float padding = cellSize * 0.08f;
        textPaint.setTextSize(cellSize * 0.5f);

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                drawCell(canvas, row, col, cellSize, padding);
            }
        }
    }

    private void drawCell(Canvas canvas, int row, int col, float cellSize, float padding) {
        float left   = col * cellSize + padding;
        float top    = row * cellSize + padding;
        float right  = left + cellSize - 2 * padding;
        float bottom = top  + cellSize - 2 * padding;

        RectF rect = new RectF(left, top, right, bottom);
        LetterTile tile = board.getTile(new Position(row, col));

        Paint paint;
        if (isSelected(row, col)) {
            paint = selectedPaint;
        } else if (tile != null && tile.hasPower()) {
            paint = powerPaint;             // purple background for power tiles
        } else {
            paint = tilePaint;
        }
        canvas.drawRoundRect(rect, padding, padding, paint);

        if (tile != null) {
            float cx = (left + right) / 2f;
            float cy = (top + bottom) / 2f - ((textPaint.descent() + textPaint.ascent()) / 2f);
            // Letter color: white for power tiles, black for normal
            textPaint.setColor(tile.hasPower() ? Color.WHITE : Color.BLACK);
            canvas.drawText(String.valueOf(tile.getLetter()), cx, cy, textPaint);

            // Tiny letter in the corner showing what kind of power it carries.
            if (tile.hasPower()) {
                powerLabelPaint.setTextSize(cellSize * 0.22f);
                String tag = powerTag(tile.getPower());
                canvas.drawText(tag,
                        right - cellSize * 0.18f,
                        bottom - cellSize * 0.06f,
                        powerLabelPaint);
            }
        }
    }

    /** One-letter badge showing what the special tile does. */
    private static String powerTag(SpecialPower p) {
        if (p instanceof RowClearPower)    return "R";
        if (p instanceof AreaBombPower)    return "A";
        if (p instanceof ColumnClearPower) return "C";
        if (p instanceof MegaBombPower)    return "M";
        return "?";
    }

    private boolean isSelected(int row, int col) {
        for (Position p : selectedPath) {
            if (p.getRow() == row && p.getCol() == col) return true;
        }
        return false;
    }

    // ─────────────────────────────────────────────────────────────────
    //  Touch handling
    // ─────────────────────────────────────────────────────────────────

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (board == null) return false;

        Position cell = cellAt(event.getX(), event.getY());

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                selectedPath.clear();
                if (cell != null) selectedPath.add(cell);
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (cell != null) addOrBacktrack(cell);
                invalidate();
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (submitListener != null && !selectedPath.isEmpty()) {
                    // Defensive copy — caller mutating their list shouldn't break us.
                    submitListener.onSubmit(new ArrayList<>(selectedPath));
                }
                selectedPath.clear();
                invalidate();
                return true;
        }
        return false;
    }

    /** Decide whether to extend the path, backtrack, or ignore the new cell. */
    private void addOrBacktrack(Position cell) {
        if (selectedPath.isEmpty()) {
            selectedPath.add(cell);
            return;
        }
        Position last = selectedPath.get(selectedPath.size() - 1);
        if (cell.equals(last)) return;   // same cell — nothing to do

        // Backtrack: finger went back to the previous-previous cell.
        if (selectedPath.size() >= 2) {
            Position secondLast = selectedPath.get(selectedPath.size() - 2);
            if (cell.equals(secondLast)) {
                selectedPath.remove(selectedPath.size() - 1);
                return;
            }
        }

        // New cell: only accept if adjacent and not already in the path.
        if (isAdjacent(last, cell) && !selectedPath.contains(cell)) {
            selectedPath.add(cell);
        }
    }

    /** 8-direction adjacency: orthogonal + diagonal, no self. */
    private static boolean isAdjacent(Position a, Position b) {
        int dr = Math.abs(a.getRow() - b.getRow());
        int dc = Math.abs(a.getCol() - b.getCol());
        return dr <= 1 && dc <= 1 && (dr + dc) > 0;
    }

    /** Convert pixel coordinates to a cell on the grid (or null if outside). */
    @Nullable
    private Position cellAt(float x, float y) {
        if (board == null) return null;
        int size = board.getSize();
        float cellSize = Math.min(getWidth(), getHeight()) / (float) size;
        int col = (int) (x / cellSize);
        int row = (int) (y / cellSize);
        if (row < 0 || row >= size || col < 0 || col >= size) return null;
        return new Position(row, col);
    }
}
