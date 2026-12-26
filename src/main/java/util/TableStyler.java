package com.hotel.util;

import java.awt.Color;
import java.awt.Font;

import javax.swing.JTable;
import javax.swing.table.JTableHeader;

public class TableStyler {

    public static void styleTable(JTable table) {

        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.setSelectionBackground(new Color(210, 225, 245));
        table.setSelectionForeground(Color.BLACK);

        table.setGridColor(new Color(220, 220, 220));
        table.setShowVerticalLines(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();

        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(30, 55, 90));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
    }
}