package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;

final class GridStyles {

    private GridStyles() {
    }

    /** Pembungkus dengan scroll horizontal agar halaman HP tidak melebar. */
    static Div wrap(Grid<?> grid, String label) {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setAllRowsVisible(true);
        grid.getElement().setAttribute("aria-label", label);
        Div wrapper = new Div(grid);
        wrapper.addClassName("mc-table");
        return wrapper;
    }
}
