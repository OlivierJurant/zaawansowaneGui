import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static class gui {
        private String nazwa;
        private boolean status;
        private String priorytet;

        public gui(String nazwa, boolean status, String priorytet) {
            this.nazwa = nazwa;
            this.status = status;
            this.priorytet = priorytet;
        }

        public String getNazwa() { return nazwa; }
        public boolean isStatus() { return status; }
        public String getPriorytet() { return priorytet; }

        public void setStatus(boolean status) { this.status = status; }
    }

    public static class ZadanieTableModel extends AbstractTableModel {
        private List<gui> zadania;
        private String[] nazwyKolumn = {"Nazwa", "Status", "Priorytet"};

        public ZadanieTableModel(List<gui> zadania) {
            this.zadania = zadania;
        }

        @Override
        public int getRowCount() { return zadania.size(); }

        @Override
        public int getColumnCount() { return nazwyKolumn.length; }

        @Override
        public String getColumnName(int column) { return nazwyKolumn[column]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            gui z = zadania.get(rowIndex);
            switch(columnIndex) {
                case 0: return z.getNazwa();
                case 1: return z.isStatus();
                case 2: return z.getPriorytet();
                default: return null;
            }
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if(columnIndex == 1) return Boolean.class;
            return String.class;
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return columnIndex == 1;
        }

        @Override
        public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
            if(columnIndex == 1) {
                zadania.get(rowIndex).setStatus((Boolean) aValue);
                fireTableCellUpdated(rowIndex, columnIndex);
            }
        }

        public void dodajZadanie(gui z) {
            zadania.add(z);
            fireTableRowsInserted(zadania.size()-1, zadania.size()-1);
        }

        public void usunZadanie(int wiersz) {
            zadania.remove(wiersz);
            fireTableRowsDeleted(wiersz, wiersz);
        }
    }

    public static class PriorytetRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object wartosc, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(tabela, wartosc, isSelected, hasFocus, row, column);
            if(wartosc != null && wartosc.toString().equals("Wysoki")) {
                c.setBackground(Color.RED);
            } else {
                c.setBackground(Color.WHITE);
            }
            if(isSelected) c.setBackground(tabela.getSelectionBackground());
            return c;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame okno = new JFrame("Menedżer Zadań");
            okno.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            okno.setSize(600, 400);

            List<gui> listaZadan = new ArrayList<>();
            listaZadan.add(new gui("Zadanie", false, "Wysoki"));

            ZadanieTableModel model = new ZadanieTableModel(listaZadan);
            JTable tabela = new JTable(model);
            tabela.getColumnModel().getColumn(2).setCellRenderer(new PriorytetRenderer());

            JPanel lewyPanel = new JPanel();
            lewyPanel.setLayout(new GridLayout(2,1,5,5));

            JButton btnDodaj = new JButton("Dodaj Zadanie");
            JButton btnUsun = new JButton("Usuń Wybrane");

            lewyPanel.add(btnDodaj);
            lewyPanel.add(btnUsun);

            btnDodaj.addActionListener(e -> {
                String nazwa = JOptionPane.showInputDialog(okno, "Nazwa zadania:");
                if(nazwa != null && !nazwa.isEmpty()) {
                    String priorytet = "Wysoki";
                    model.dodajZadanie(new gui(nazwa, false, priorytet));
                }
            });

            btnUsun.addActionListener(e -> {
                int wiersz = tabela.getSelectedRow();
                if(wiersz != -1) model.usunZadanie(wiersz);
            });

            JSplitPane panelPrawy  = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, lewyPanel, new JScrollPane(tabela));
            panelPrawy .setDividerLocation(150);
            okno.add(panelPrawy);
            okno.setLocationRelativeTo(null);
            okno.setVisible(true);
        });
    }
}
