

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class SortingVisualizerRace extends JFrame {

    private BarPanel mainPanel;
    private JButton generateBtn, startBtn, raceBtn, inputBtn;
    private JSlider sizeSlider, speedSlider;
    private JComboBox<String> algoBox;
    private JTextField inputField;
    private JLabel statusLabel, timeLabel, swapsLabel;

    private int[] arr;
    private final int MIN_SIZE = 5;
    private final int MAX_SIZE = 60;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SortingVisualizerRace().setVisible(true));
    }

    public SortingVisualizerRace() {
        setTitle("Sorting Visualizer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top controls
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBorder(new EmptyBorder(6, 10, 0, 10));
        add(top, BorderLayout.NORTH);

        // ✅ Updated combo box with Quick and Merge
        algoBox = new JComboBox<>(new String[]{
                "Bubble Sort", "Selection Sort", "Insertion Sort", "Quick Sort", "Merge Sort"
        });
        top.add(algoBox);

        sizeSlider = new JSlider(MIN_SIZE, MAX_SIZE, 20);
        sizeSlider.setPreferredSize(new Dimension(160, 40));
        top.add(new JLabel("Size:"));
        top.add(sizeSlider);

        speedSlider = new JSlider(5, 300, 90);
        speedSlider.setPreferredSize(new Dimension(160, 40));
        top.add(new JLabel("Speed:"));
        top.add(speedSlider);

        generateBtn = new JButton("Generate Random");
        top.add(generateBtn);

        inputField = new JTextField();
        inputField.setPreferredSize(new Dimension(200, 28));
        inputField.setToolTipText("Enter comma-separated numbers e.g. 5,3,9,1");
        top.add(inputField);

        inputBtn = new JButton("Use Input");
        top.add(inputBtn);

        startBtn = new JButton("Start Single");
        top.add(startBtn);

        raceBtn = new JButton("Race Mode");
        top.add(raceBtn);

        // Main panel
        mainPanel = new BarPanel();
        add(mainPanel, BorderLayout.CENTER);

        // Bottom status
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        bottom.setBorder(new EmptyBorder(0, 10, 10, 10));
        statusLabel = new JLabel("Ready");
        timeLabel = new JLabel("Time: 0 ms");
        swapsLabel = new JLabel("Swaps: 0");
        bottom.add(statusLabel);
        bottom.add(new JSeparator(SwingConstants.VERTICAL));
        bottom.add(timeLabel);
        bottom.add(new JSeparator(SwingConstants.VERTICAL));
        bottom.add(swapsLabel);
        add(bottom, BorderLayout.SOUTH);

        // Actions
        generateBtn.addActionListener(e -> generateRandomArray());
        inputBtn.addActionListener(e -> useInputArray());
        startBtn.addActionListener(e -> startSingleSort());
        raceBtn.addActionListener(e -> startRace());

        sizeSlider.addChangeListener(e -> generateRandomArray());

        generateRandomArray();
    }

    private void generateRandomArray() {
        int size = sizeSlider.getValue();
        arr = new int[size];
        Random r = new Random();
        for (int i = 0; i < size; i++) arr[i] = r.nextInt(200) + 5;
        mainPanel.setArray(arr);
        statusLabel.setText("Random array generated (" + size + " elements)");
        timeLabel.setText("Time: 0 ms");
        swapsLabel.setText("Swaps: 0");
    }

    private void useInputArray() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) { JOptionPane.showMessageDialog(this,"Enter numbers separated by commas."); return; }
        String[] parts = text.split(",");
        if (parts.length < MIN_SIZE || parts.length > MAX_SIZE) {
            JOptionPane.showMessageDialog(this,"Array size must be between "+MIN_SIZE+" and "+MAX_SIZE);
            return;
        }
        int[] userArr = new int[parts.length];
        try { for(int i=0;i<parts.length;i++) userArr[i]=Integer.parseInt(parts[i].trim()); }
        catch(Exception e){ JOptionPane.showMessageDialog(this,"Invalid input format."); return; }
        arr = userArr;
        sizeSlider.setValue(arr.length);
        mainPanel.setArray(arr);
        statusLabel.setText("Using user-provided array ("+arr.length+" elements)");
        timeLabel.setText("Time: 0 ms"); swapsLabel.setText("Swaps: 0");
    }

    private void startSingleSort() {
        disableControls(true);
        String algo = (String) algoBox.getSelectedItem();
        int speed = speedSlider.getValue();
        int[] work = arr.clone();
        mainPanel.setArray(work);
        AtomicInteger swapCounter = new AtomicInteger(0);
        statusLabel.setText(algo + " running...");
        timeLabel.setText("Time: ...");
        swapsLabel.setText("Swaps: 0");

        new Thread(() -> {
            long t0 = System.nanoTime();
            // ✅ Added Quick and Merge
            if ("Bubble Sort".equals(algo)) bubbleSort(work, speed, mainPanel, swapCounter);
            else if ("Selection Sort".equals(algo)) selectionSort(work, speed, mainPanel, swapCounter);
            else if ("Insertion Sort".equals(algo)) insertionSort(work, speed, mainPanel, swapCounter);
            else if ("Quick Sort".equals(algo)) quickSort(work, 0, work.length - 1, speed, mainPanel, swapCounter);
            else if ("Merge Sort".equals(algo)) mergeSort(work, 0, work.length - 1, speed, mainPanel, swapCounter);

            long t1 = System.nanoTime();
            long ms = (t1-t0)/1_000_000;
            SwingUtilities.invokeLater(() -> {
                mainPanel.markSorted();
                statusLabel.setText(algo + " finished");
                timeLabel.setText("Time: "+ms+" ms");
                swapsLabel.setText("Swaps: "+swapCounter.get());
                disableControls(false);
            });
        }).start();
    }

    // --- Quick Sort ---
    private void quickSort(int[] arr, int low, int high, int speed, BarPanel panel, AtomicInteger swapCounter) {
        if(low<high){
            int pi = partition(arr, low, high, speed, panel, swapCounter);
            quickSort(arr, low, pi-1, speed, panel, swapCounter);
            quickSort(arr, pi+1, high, speed, panel, swapCounter);
        }
    }

    private int partition(int[] arr,int low,int high,int speed,BarPanel panel,AtomicInteger swapCounter){
        int pivot = arr[high];
        int i = low-1;
        for(int j=low;j<high;j++){
            panel.highlight(j, high, Color.MAGENTA);
            sleep(speed);
            if(arr[j]<pivot){
                i++;
                int tmp = arr[i]; arr[i]=arr[j]; arr[j]=tmp;
                swapCounter.incrementAndGet();
                panel.setArray(arr); panel.repaint();
                sleep(speed);
            }
            panel.resetHighlight(j, high);
        }
        int tmp = arr[i+1]; arr[i+1]=arr[high]; arr[high]=tmp;
        swapCounter.incrementAndGet();
        panel.setArray(arr); panel.repaint(); sleep(speed);
        return i+1;
    }

    // --- Merge Sort ---
    private void mergeSort(int[] arr,int l,int r,int speed,BarPanel panel,AtomicInteger swapCounter){
        if(l<r){
            int m=(l+r)/2;
            mergeSort(arr,l,m,speed,panel,swapCounter);
            mergeSort(arr,m+1,r,speed,panel,swapCounter);
            merge(arr,l,m,r,speed,panel,swapCounter);
        }
    }

    private void merge(int[] arr,int l,int m,int r,int speed,BarPanel panel,AtomicInteger swapCounter){
        int n1=m-l+1, n2=r-m;
        int[] L=new int[n1]; int[] R=new int[n2];
        System.arraycopy(arr,l,L,0,n1); System.arraycopy(arr,m+1,R,0,n2);
        int i=0,j=0,k=l;
        while(i<n1 && j<n2){
            panel.highlight(k,k,Color.ORANGE);
            sleep(speed);
            if(L[i]<=R[j]) arr[k++]=L[i++];
            else arr[k++]=R[j++];
            swapCounter.incrementAndGet(); panel.setArray(arr); panel.repaint();
        }
        while(i<n1){ arr[k++]=L[i++]; panel.setArray(arr); panel.repaint(); sleep(speed); }
        while(j<n2){ arr[k++]=R[j++]; panel.setArray(arr); panel.repaint(); sleep(speed); }
    }

    // ------------------- Rest remains the same (race mode untouched) -------------------
    private void startRace() {
        disableControls(true);
        int speed = speedSlider.getValue();
        int[] base = arr.clone();

        JFrame raceFrame = new JFrame("Race Mode");
        raceFrame.setSize(1200,600);
        raceFrame.setLayout(new GridLayout(1,3,6,6));
        raceFrame.setLocationRelativeTo(null);

        BarPanel p1 = new BarPanel(); p1.setArray(base.clone());
        BarPanel p2 = new BarPanel(); p2.setArray(base.clone());
        BarPanel p3 = new BarPanel(); p3.setArray(base.clone());

        raceFrame.add(wrapPanel("Bubble Sort", p1));
        raceFrame.add(wrapPanel("Selection Sort", p2));
        raceFrame.add(wrapPanel("Insertion Sort", p3));

        raceFrame.setVisible(true);

        AtomicInteger s1 = new AtomicInteger(0), s2 = new AtomicInteger(0), s3 = new AtomicInteger(0);
        long[] times = new long[3];

        Thread t1 = new Thread(() -> { long t0 = System.nanoTime(); bubbleSort(p1.getArray(), speed, p1, s1); times[0]=(System.nanoTime()-t0)/1_000_000; p1.markSorted(); });
        Thread t2 = new Thread(() -> { long t0 = System.nanoTime(); selectionSort(p2.getArray(), speed, p2, s2); times[1]=(System.nanoTime()-t0)/1_000_000; p2.markSorted(); });
        Thread t3 = new Thread(() -> { long t0 = System.nanoTime(); insertionSort(p3.getArray(), speed, p3, s3); times[2]=(System.nanoTime()-t0)/1_000_000; p3.markSorted(); });

        t1.start(); t2.start(); t3.start();

        new Thread(() -> {
            try { t1.join(); t2.join(); t3.join(); } catch(InterruptedException e){}

            String[] names = {"Bubble","Selection","Insertion"};
            long[] sw = {s1.get(), s2.get(), s3.get()};

            // sort by times for leaderboard
            for(int i=0;i<2;i++) {
                for(int j=i+1;j<3;j++) {
                    if(times[i]>times[j]) {
                        long tmp = times[i]; times[i]=times[j]; times[j]=tmp;
                        String t = names[i]; names[i]=names[j]; names[j]=t;
                        long ttmp=sw[i]; sw[i]=sw[j]; sw[j]=ttmp;
                    }
                }
            }

            StringBuilder sb = new StringBuilder("<html>Race Finished!<br/>Leaderboard:<br/>");
            for(int i=0;i<3;i++) sb.append((i+1)+". "+names[i]+" - "+times[i]+" ms, Swaps: "+sw[i]+"<br/>");
            sb.append("</html>");

            JLabel res = new JLabel(sb.toString(),SwingConstants.CENTER);
            res.setFont(new Font("Arial",Font.BOLD,16));
            raceFrame.getContentPane().add(res, BorderLayout.SOUTH);
            raceFrame.validate();
            raceFrame.repaint();
            disableControls(false);
        }).start();
    }

    private JPanel wrapPanel(String title, BarPanel p){
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(p, BorderLayout.CENTER);
        return panel;
    }

    private void disableControls(boolean disable){
        SwingUtilities.invokeLater(() -> {
            generateBtn.setEnabled(!disable);
            startBtn.setEnabled(!disable);
            raceBtn.setEnabled(!disable);
            inputBtn.setEnabled(!disable);
            sizeSlider.setEnabled(!disable);
            speedSlider.setEnabled(!disable);
            algoBox.setEnabled(!disable);
            inputField.setEnabled(!disable);
        });
    }

    // Sorting algorithms
    private void bubbleSort(int[] a,int speed,BarPanel panel,AtomicInteger swapCounter){
        int n=a.length;
        for(int i=0;i<n-1;i++){
            for(int j=0;j<n-i-1;j++){
                panel.highlight(j,j+1,Color.YELLOW);
                sleep(speed);
                if(a[j]>a[j+1]){
                    panel.highlight(j,j+1,Color.RED);
                    int tmp=a[j]; a[j]=a[j+1]; a[j+1]=tmp;
                    swapCounter.incrementAndGet();
                    panel.setArray(a); panel.repaint();
                    sleep(speed);
                }
                panel.resetHighlight(j,j+1);
            }
        }
    }

    private void selectionSort(int[] a,int speed,BarPanel panel,AtomicInteger swapCounter){
        int n=a.length;
        for(int i=0;i<n-1;i++){
            int min=i;
            for(int j=i+1;j<n;j++){
                panel.highlight(min,j,Color.YELLOW);
                sleep(speed);
                if(a[j]<a[min]){
                    panel.resetHighlight(min,j);
                    min=j;
                    panel.highlight(min,j,Color.CYAN);
                    sleep(Math.max(20,speed/3));
                }else panel.resetHighlight(min,j);
            }
            if(min!=i){
                panel.highlight(i,min,Color.RED);
                int tmp=a[i]; a[i]=a[min]; a[min]=tmp;
                swapCounter.incrementAndGet();
                panel.setArray(a); panel.repaint();
                sleep(speed); panel.resetHighlight(i,min);
            }
        }
    }

    private void insertionSort(int[] a,int speed,BarPanel panel,AtomicInteger swapCounter){
        int n=a.length;
        for(int i=1;i<n;i++){
            int j=i;
            while(j>0 && a[j-1]>a[j]){
                panel.highlight(j,j-1,Color.RED);
                int tmp=a[j]; a[j]=a[j-1]; a[j-1]=tmp;
                swapCounter.incrementAndGet();
                panel.setArray(a); panel.repaint();
                sleep(speed);
                panel.resetHighlight(j,j-1);
                j--;
            }
            sleep(Math.max(20,speed/2));
        }
    }

    private void sleep(int t){
        try{ Thread.sleep(t);}catch(Exception ignored){}
    }

    // BarPanel
    static class BarPanel extends JPanel{
        private int[] array=new int[0];
        private int highlightA=-1, highlightB=-1;
        private Color highlightColor=Color.YELLOW;
        private boolean sortedMark=false;

        BarPanel(){ setBackground(new Color(240, 240, 255)); }

        void setArray(int[] a){ array=a.clone(); sortedMark=false; repaint();}
        int[] getArray(){ return array; }
        void highlight(int i,int j,Color c){ highlightA=i; highlightB=j; highlightColor=c; repaint();}
        void resetHighlight(int i,int j){ if((i==highlightA && j==highlightB)||(i==highlightB && j==highlightA)){highlightA=-1;highlightB=-1; repaint();}}
        void markSorted(){ sortedMark=true; repaint(); }

        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            if(array==null || array.length==0){ g.setColor(Color.GRAY); g.drawString("No array", getWidth()/2-20,getHeight()/2); return; }

            int w=getWidth(), h=getHeight(), n=array.length;
            int barWidth=Math.max(2,w/n);
            int max=1; for(int v:array) if(v>max) max=v;

            for(int i=0;i<n;i++){
                int val=array[i];
                int barH=(int)((double)val/max*(h-30));
                int x=i*barWidth, y=h-barH-20;
                Color base=new Color(150,200,250); if(sortedMark) base=new Color(150,250,180);
                if(i==highlightA || i==highlightB) base=highlightColor;

                g.setColor(base); g.fillRect(x+2,y,barWidth-4,barH);
                g.setColor(base.darker()); g.drawRect(x+2,y,barWidth-4,barH);

                if(n<=30){
                    g.setColor(Color.BLACK);
                    String s=String.valueOf(val);
                    int sw=g.getFontMetrics().stringWidth(s);
                    g.drawString(s,x+2+(barWidth-4-sw)/2,y+barH+12);
                }
            }
        }
    }
}