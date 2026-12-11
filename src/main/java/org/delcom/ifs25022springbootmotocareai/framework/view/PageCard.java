package org.delcom.ifs25022springbootmotocareai.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;

public class PageCard extends Div {

    public PageCard(String title, Component... children) {
        addClassName("mc-card");
        if (title != null) {
            add(new H2(title));
        }
        add(children);
    }
}
