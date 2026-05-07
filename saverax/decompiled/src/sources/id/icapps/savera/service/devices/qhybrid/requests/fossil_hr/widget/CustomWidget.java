package id.icapps.savera.service.devices.qhybrid.requests.fossil_hr.widget;

import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes15.dex */
public class CustomWidget extends Widget {
    private int angle;
    private int distance;
    private ArrayList<CustomWidgetElement> elements;
    private String name;

    public CustomWidget(String name, int angle, int distance, String fontColor) {
        super(null, angle, distance, fontColor);
        this.elements = new ArrayList<>();
        this.angle = angle;
        this.distance = distance;
        this.name = name;
    }

    public void setElements(ArrayList<CustomWidgetElement> elements) {
        this.elements = elements;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ArrayList<CustomWidgetElement> getElements() {
        return this.elements;
    }

    public void addElement(CustomWidgetElement element) {
        this.elements.add(element);
    }

    public boolean updateElementValue(String id2, String value) {
        boolean updatedValue = false;
        Iterator<CustomWidgetElement> it = this.elements.iterator();
        while (it.hasNext()) {
            CustomWidgetElement element = it.next();
            String elementId = element.getId();
            if (elementId != null && elementId.equals(id2)) {
                element.setValue(value);
                updatedValue = true;
            }
        }
        return updatedValue;
    }

    private CustomWidgetElement getElement(String id2) {
        Iterator<CustomWidgetElement> it = this.elements.iterator();
        while (it.hasNext()) {
            CustomWidgetElement element = it.next();
            String elementId = element.getId();
            if (elementId != null && elementId.equals(id2)) {
                return element;
            }
        }
        return null;
    }

    public String getName() {
        return this.name;
    }
}
