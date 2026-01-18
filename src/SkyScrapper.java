import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Random;

/**
 * Строительная компания "BuildMaster Pro"
 * Анимированное приложение для демонстрации строительных процессов
 * @author Черкасов Матвей
 */
public class SkyScrapper extends JFrame {
    
    // Основные элементы
    private static SkyScrapper app;
    private static long lastFrameTime;
    
    // Изображения
    private static Image background;      // Фон строительной площадки
    private static Image crane;           // Подъемный кран
    private static Image brick;           // Кирпич
    private static Image worker;          // Рабочий
    private static Image blueprint;       // Чертеж
    private static Image logo;           // Логотип компании
    
    // Параметры анимации
    private static float craneX = 100;
    private static float craneY = 50;
    private static float craneSpeed = 80;
    private static float craneAngle = 0;
    
    private static float brickX = 150;
    private static float brickY = -50;
    private static float brickSpeed = 150;
    
    private static float workerX = 300;
    private static float workerY = 400;
    private static float workerSpeed = 100;
    private static boolean workerMovingRight = true;
    
    // Падающие элементы (кирпичи, инструменты)
    private static ArrayList<FallingObject> fallingObjects = new ArrayList<>();
    private static Random random = new Random();
    
    // Статистика
    private static int bricksPlaced = 0;
    private static int buildingsCompleted = 0;
    private static int qualityScore = 100;
    
    // Цвета
    private static final Color CONSTRUCTION_YELLOW = new Color(255, 204, 0);
    private static final Color SAFETY_ORANGE = new Color(255, 102, 0);
    private static final Color STEEL_BLUE = new Color(70, 130, 180);
    
    public static void main(String[] args) {
        try {
            app = new SkyScrapper();
            app.setTitle("BuildMaster Pro - Система управления строительством");
            app.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            app.setLocation(100, 50);
            app.setSize(1000, 700);
            app.setResizable(false);
            
            // Инициализация времени
            lastFrameTime = System.nanoTime();
            
            // Создаем тестовые изображения если настоящие не найдены
            createTestImages();
            
            // Инициализируем падающие объекты
            for (int i = 0; i < 15; i++) {
                fallingObjects.add(new FallingObject());
            }
            
            ConstructionPanel panel = new ConstructionPanel();
            
            // Добавляем обработчик кликов мыши для "размещения кирпичей"
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int x = e.getX();
                    int y = e.getY();
                    
                    // Проверяем, кликнули ли по падающему кирпичу
                    for (FallingObject obj : fallingObjects) {
                        if (obj.type == 0 && // кирпич
                            x >= obj.x - 10 && x <= obj.x + 10 &&
                            y >= obj.y - 10 && y <= obj.y + 10) {
                            
                            bricksPlaced++;
                            qualityScore = Math.min(100, qualityScore + 2);
                            
                            // Каждые 10 кирпичей - новое здание
                            if (bricksPlaced % 10 == 0) {
                                buildingsCompleted++;
                                app.setTitle(String.format(
                                    "BuildMaster Pro - Здания: %d | Кирпичи: %d | Качество: %d%%", 
                                    buildingsCompleted, bricksPlaced, qualityScore
                                ));
                            }
                            
                            // Удаляем "уложенный" кирпич и создаем новый
                            fallingObjects.remove(obj);
                            fallingObjects.add(new FallingObject());
                            break;
                        }
                    }
                }
            });
            
            // Добавляем обработчик движения мыши для крана
            panel.addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    // Кран следит за курсором мыши
                    craneX = e.getX() - 50;
                    craneY = e.getY() - 100;
                    
                    // Вычисляем угол для стрелы крана
                    craneAngle = (float) Math.toDegrees(Math.atan2(
                        e.getY() - (craneY + 100), 
                        e.getX() - (craneX + 50)
                    ));
                }
            });
            
            app.add(panel);
            app.setVisible(true);
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, 
                "Ошибка при запуске приложения: " + e.getMessage(),
                "Ошибка", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Метод для создания тестовых изображений
    private static void createTestImages() {
        // Пытаемся загрузить реальные изображения
        try {
            background = javax.imageio.ImageIO.read(SkyScrapper.class.getResourceAsStream("background.png"));
        } catch (Exception e) {
            background = createBuildingSiteBackground();
        }
        
        try {
            crane = javax.imageio.ImageIO.read(SkyScrapper.class.getResourceAsStream("crane.png"));
        } catch (Exception e) {
            crane = createCraneImage();
        }
        
        try {
            brick = javax.imageio.ImageIO.read(SkyScrapper.class.getResourceAsStream("brick.png"));
        } catch (Exception e) {
            brick = createBrickImage();
        }
        
        try {
            worker = javax.imageio.ImageIO.read(SkyScrapper.class.getResourceAsStream("worker.png"));
        } catch (Exception e) {
            worker = createWorkerImage();
        }
        
        try {
            blueprint = javax.imageio.ImageIO.read(SkyScrapper.class.getResourceAsStream("blueprint.png"));
        } catch (Exception e) {
            blueprint = createBlueprintImage();
        }
        
        try {
            logo = javax.imageio.ImageIO.read(SkyScrapper.class.getResourceAsStream("logo.png"));
        } catch (Exception e) {
            logo = createLogoImage();
        }
    }
    
    // Метод отрисовки
    private static void onRepaint(Graphics g) {
        // Расчет времени между кадрами
        long currentTime = System.nanoTime();
        float deltaTime = (currentTime - lastFrameTime) * 0.000000001f;
        lastFrameTime = currentTime;
        
        int width = app.getContentPane().getWidth();
        int height = app.getContentPane().getHeight();
        
        // Очистка экрана
        g.setColor(new Color(173, 216, 230)); // Светло-голубой небо
        g.fillRect(0, 0, width, height);
        
        // Рисуем фон строительной площадки
        if (background != null) {
            g.drawImage(background, 0, 0, width, height, null);
        }
        
        // Рисуем землю/строительную площадку
        g.setColor(new Color(139, 69, 19)); // Коричневый цвет земли
        g.fillRect(0, height - 150, width, 150);
        
        // Рисуем сетку строительной разметки
        g.setColor(Color.YELLOW);
        ((Graphics2D)g).setStroke(new BasicStroke(2));
        for (int i = 0; i < width; i += 50) {
            g.drawLine(i, height - 150, i, height);
        }
        for (int i = height - 150; i < height; i += 30) {
            g.drawLine(0, i, width, i);
        }
        
        // Рисуем строящиеся здания
        drawBuildings(g, width, height);
        
        // Анимация подъемного крана
        drawCrane(g, deltaTime);
        
        // Анимация рабочего
        drawWorker(g, deltaTime, width);
        
        // Падающие кирпичи и инструменты
        drawFallingObjects(g, deltaTime, width, height);
        
        // Рисуем чертеж
        if (blueprint != null) {
            g.drawImage(blueprint, width - 200, 20, 180, 120, null);
        }
        
        // Рисуем логотип компании
        if (logo != null) {
            g.drawImage(logo, 20, 20, 150, 80, null);
        }
        
        // Интерфейс информации
        drawUI(g, width, height);
        
        // Инструкция
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("Управление: двигайте мышь для управления краном, кликайте на падающие кирпичи", 200, height - 20);
    }
    
    // Метод для рисования строящихся зданий
    private static void drawBuildings(Graphics g, int width, int height) {
        // Здание 1 (в процессе)
        g.setColor(new Color(192, 192, 192)); // Серый - бетон
        g.fillRect(100, height - 300, 120, 150);
        
        // Окна
        g.setColor(new Color(135, 206, 250)); // Голубые окна
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 3; j++) {
                g.fillRect(110 + i * 30, height - 280 + j * 40, 20, 30);
            }
        }
        
        // Здание 2 (почти готово)
        g.setColor(new Color(210, 180, 140)); // Бежевый - кирпич
        g.fillRect(250, height - 400, 150, 250);
        
        // Крыша
        g.setColor(new Color(139, 0, 0)); // Темно-красная крыша
        int[] xPoints = {250, 325, 400};
        int[] yPoints = {height - 400, height - 450, height - 400};
        g.fillPolygon(xPoints, yPoints, 3);
        
        // Здание 3 (фундамент)
        g.setColor(new Color(105, 105, 105)); // Темно-серый фундамент
        g.fillRect(500, height - 200, 200, 50);
        
        // Стальные балки
        g.setColor(STEEL_BLUE);
        for (int i = 0; i < 5; i++) {
            g.fillRect(510 + i * 35, height - 350, 15, 150);
        }
        
        // Добавляем строительные леса
        g.setColor(SAFETY_ORANGE);
        for (int i = 0; i < 8; i++) {
            g.drawRect(495, height - 350 + i * 30, 210, 1);
        }
        for (int i = 0; i < 7; i++) {
            g.drawLine(495 + i * 35, height - 350, 495 + i * 35, height - 130);
        }
    }
    
    // Метод для рисования крана
    private static void drawCrane(Graphics g, float deltaTime) {
        // Основание крана
        g.setColor(Color.RED);
        g.fillRect((int)craneX + 45, (int)craneY + 170, 10, 100);
        
        // Поворотная платформа
        g.setColor(Color.DARK_GRAY);
        g.fillOval((int)craneX + 35, (int)craneY + 160, 30, 30);
        
        // Стрела крана
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(CONSTRUCTION_YELLOW);
        g2d.setStroke(new BasicStroke(8));
        
        // Вращаем стрелу
        g2d.rotate(Math.toRadians(craneAngle), craneX + 50, craneY + 175);
        g2d.drawLine((int)craneX + 50, (int)craneY + 175, (int)craneX + 200, (int)craneY + 175);
        g2d.rotate(-Math.toRadians(craneAngle), craneX + 50, craneY + 175);
        
        // Трос с крюком
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        int hookX = (int)(craneX + 50 + 150 * Math.cos(Math.toRadians(craneAngle)));
        int hookY = (int)(craneY + 175 + 150 * Math.sin(Math.toRadians(craneAngle)));
        g2d.drawLine(hookX, hookY, hookX, hookY + 50);
        
        // Крюк
        g2d.setColor(Color.GRAY);
        int[] hookXPoints = {hookX - 10, hookX, hookX + 10, hookX};
        int[] hookYPoints = {hookY + 40, hookY + 50, hookY + 40, hookY + 30};
        g2d.fillPolygon(hookXPoints, hookYPoints, 4);
        
        // Груз на крюке (кирпичи)
        g2d.setColor(new Color(165, 42, 42));
        g2d.fillRect(hookX - 15, hookY + 50, 30, 20);
        g2d.fillRect(hookX - 20, hookY + 70, 40, 15);
    }
    
    // Метод для рисования рабочего
    private static void drawWorker(Graphics g, float deltaTime, int width) {
        // Движение рабочего
        if (workerMovingRight) {
            workerX += workerSpeed * deltaTime;
            if (workerX > width - 100) {
                workerMovingRight = false;
            }
        } else {
            workerX -= workerSpeed * deltaTime;
            if (workerX < 100) {
                workerMovingRight = true;
            }
        }
        
        // Рисуем рабочего
        if (worker != null) {
            g.drawImage(worker, (int)workerX, (int)workerY, 60, 100, null);
        } else {
            // Рисуем схематичного рабочего
            g.setColor(SAFETY_ORANGE);
            g.fillOval((int)workerX + 15, (int)workerY, 30, 30); // Голова
            g.fillRect((int)workerX + 20, (int)workerY + 30, 20, 50); // Тело
            g.fillRect((int)workerX, (int)workerY + 40, 20, 10); // Левая рука
            g.fillRect((int)workerX + 40, (int)workerY + 40, 20, 10); // Правая рука
            g.fillRect((int)workerX + 15, (int)workerY + 80, 10, 20); // Левая нога
            g.fillRect((int)workerX + 35, (int)workerY + 80, 10, 20); // Правая нога
            
            // Инструмент в руке
            g.setColor(Color.DARK_GRAY);
            g.fillRect((int)workerX + 55, (int)workerY + 35, 30, 5);
        }
    }
    
    // Метод для рисования падающих объектов
    private static void drawFallingObjects(Graphics g, float deltaTime, int width, int height) {
        for (FallingObject obj : fallingObjects) {
            obj.update(deltaTime, width, height);
            obj.draw(g);
        }
    }
    
    // Метод для рисования интерфейса
    private static void drawUI(Graphics g, int width, int height) {
        // Панель информации
        g.setColor(new Color(0, 0, 0, 200)); // Полупрозрачный черный
        g.fillRect(width - 300, 150, 280, 180);
        
        // Текст информации
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("СТАТИСТИКА СТРОИТЕЛЬСТВА", width - 290, 180);
        
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString(String.format("Построено зданий: %d", buildingsCompleted), width - 290, 210);
        g.drawString(String.format("Уложено кирпичей: %d", bricksPlaced), width - 290, 240);
        g.drawString(String.format("Качество работы: %d%%", qualityScore), width - 290, 270);
        g.drawString("Этап: Активное строительство", width - 290, 300);
        
        // Индикатор прогресса
        g.setColor(SAFETY_ORANGE);
        g.drawRect(width - 290, 310, 200, 15);
        g.fillRect(width - 290, 310, (int)(200 * (bricksPlaced % 10 / 10.0)), 15);
        
        // Логотип и название компании
        g.setColor(new Color(0, 51, 102)); // Темно-синий
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString("BUILDMASTER PRO", 180, 50);
        
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString("Проектирование • Подряд • Контроль качества", 180, 80);
    }
    
    // Класс для падающих объектов
    private static class FallingObject {
        float x, y;
        float speed;
        int type; // 0-кирпич, 1-инструмент, 2-документ
        Color color;
        float rotation;
        float rotationSpeed;
        
        FallingObject() {
            reset();
        }
        
        void reset() {
            x = random.nextInt(800) + 50;
            y = -random.nextInt(100);
            speed = 50 + random.nextInt(100);
            type = random.nextInt(3);
            rotation = random.nextFloat() * 360;
            rotationSpeed = random.nextFloat() * 100 - 50;
            
            switch(type) {
                case 0: color = new Color(165, 42, 42); break; // Кирпич
                case 1: color = Color.YELLOW; break; // Инструмент
                case 2: color = Color.WHITE; break; // Документ
            }
        }
        
        void update(float deltaTime, int width, int height) {
            y += speed * deltaTime;
            rotation += rotationSpeed * deltaTime;
            
            if (y > height) {
                reset();
                if (type == 0) { // Если кирпич упал мимо
                    qualityScore = Math.max(0, qualityScore - 5);
                }
            }
        }
        
        void draw(Graphics g) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setColor(color);
            
            // Сохраняем текущую трансформацию
            java.awt.geom.AffineTransform oldTransform = g2d.getTransform();
            
            // Применяем вращение
            g2d.rotate(Math.toRadians(rotation), x, y);
            
            switch(type) {
                case 0: // Кирпич
                    g2d.fillRect((int)x - 15, (int)y - 8, 30, 16);
                    g2d.setColor(color.darker());
                    g2d.drawRect((int)x - 15, (int)y - 8, 30, 16);
                    break;
                    
                case 1: // Инструмент (гаечный ключ)
                    g2d.fillOval((int)x - 10, (int)y - 10, 20, 20);
                    g2d.setColor(Color.BLACK);
                    g2d.fillRect((int)x - 15, (int)y - 3, 30, 6);
                    break;
                    
                case 2: // Документ (чертеж)
                    g2d.fillRect((int)x - 12, (int)y - 15, 24, 30);
                    g2d.setColor(Color.BLUE);
                    g2d.drawLine((int)x - 8, (int)y - 10, (int)x + 8, (int)y - 10);
                    g2d.drawLine((int)x - 8, (int)y, (int)x + 8, (int)y);
                    g2d.drawLine((int)x - 8, (int)y + 10, (int)x + 8, (int)y + 10);
                    break;
            }
            
            // Восстанавливаем трансформацию
            g2d.setTransform(oldTransform);
        }
    }
    
    // Методы для создания тестовых изображений
    private static Image createBuildingSiteBackground() {
        BufferedImage img = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        
        // Градиентное небо
        GradientPaint gradient = new GradientPaint(0, 0, new Color(135, 206, 235), 0, 300, new Color(255, 255, 255));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, 800, 300);
        
        // Солнце
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(700, 50, 60, 60);
        
        // Облака
        g2d.setColor(Color.WHITE);
        for (int i = 0; i < 5; i++) {
            int x = 100 + i * 150;
            g2d.fillOval(x, 80 + i * 10, 80, 40);
            g2d.fillOval(x + 30, 70 + i * 10, 70, 35);
        }
        
        g2d.dispose();
        return img;
    }
    
    private static Image createCraneImage() {
        BufferedImage img = new BufferedImage(100, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        
        // Прозрачный фон
        g2d.setColor(new Color(0, 0, 0, 0));
        g2d.fillRect(0, 0, 100, 200);
        
        // Рисуем кран
        g2d.setColor(Color.RED);
        g2d.fillRect(45, 70, 10, 100);
        
        g2d.setColor(Color.DARK_GRAY);
        g2d.fillOval(35, 60, 30, 30);
        
        g2d.setColor(CONSTRUCTION_YELLOW);
        g2d.setStroke(new BasicStroke(5));
        g2d.drawLine(50, 75, 90, 75);
        
        g2d.dispose();
        return img;
    }
    
    private static Image createBrickImage() {
        BufferedImage img = new BufferedImage(30, 15, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        
        g2d.setColor(new Color(165, 42, 42));
        g2d.fillRect(0, 0, 30, 15);
        
        // Текстура кирпича
        g2d.setColor(new Color(139, 0, 0));
        g2d.drawRect(0, 0, 29, 14);
        g2d.drawLine(15, 0, 15, 14);
        
        g2d.dispose();
        return img;
    }
    
    private static Image createWorkerImage() {
        BufferedImage img = new BufferedImage(60, 100, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        
        // Прозрачный фон
        g2d.setColor(new Color(0, 0, 0, 0));
        g2d.fillRect(0, 0, 60, 100);
        
        // Рисуем рабочего
        g2d.setColor(SAFETY_ORANGE);
        g2d.fillOval(15, 0, 30, 30);
        g2d.fillRect(20, 30, 20, 50);
        g2d.fillRect(0, 40, 20, 10);
        g2d.fillRect(40, 40, 20, 10);
        g2d.fillRect(15, 80, 10, 20);
        g2d.fillRect(35, 80, 10, 20);
        
        // Каска
        g2d.setColor(Color.YELLOW);
        g2d.fillArc(10, 5, 40, 20, 0, 180);
        
        g2d.dispose();
        return img;
    }
    
    private static Image createBlueprintImage() {
        BufferedImage img = new BufferedImage(180, 120, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        
        // Фон чертежа
        g2d.setColor(new Color(240, 240, 210)); // Светло-бежевый
        g2d.fillRect(0, 0, 180, 120);
        
        // Сетка чертежа
        g2d.setColor(new Color(200, 200, 200));
        for (int i = 0; i < 180; i += 10) {
            g2d.drawLine(i, 0, i, 120);
        }
        for (int i = 0; i < 120; i += 10) {
            g2d.drawLine(0, i, 180, i);
        }
        
        // Чертеж здания
        g2d.setColor(Color.BLUE);
        g2d.setStroke(new BasicStroke(2));
        
        // Контуры здания
        g2d.drawRect(30, 20, 120, 80);
        g2d.drawLine(30, 20, 90, 10);
        g2d.drawLine(150, 20, 90, 10);
        
        // Окна
        for (int i = 0; i < 4; i++) {
            g2d.drawRect(40 + i * 25, 40, 15, 25);
        }
        
        // Размерные линии
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawLine(30, 105, 150, 105);
        g2d.drawLine(30, 103, 30, 107);
        g2d.drawLine(150, 103, 150, 107);
        g2d.drawString("12.0m", 80, 115);
        
        g2d.dispose();
        return img;
    }
    
    private static Image createLogoImage() {
        BufferedImage img = new BufferedImage(150, 80, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        
        // Прозрачный фон
        g2d.setColor(new Color(0, 0, 0, 0));
        g2d.fillRect(0, 0, 150, 80);
        
        // Фон логотипа
        g2d.setColor(new Color(0, 51, 102)); // Темно-синий
        g2d.fillRoundRect(0, 0, 150, 80, 20, 20);
        
        // Иконка здания
        g2d.setColor(Color.WHITE);
        g2d.fillRect(20, 25, 30, 40);
        g2d.fillRect(50, 35, 30, 30);
        g2d.fillRect(80, 20, 30, 45);
        
        // Крыши
        int[] roof1X = {20, 35, 50};
        int[] roof1Y = {25, 10, 25};
        g2d.fillPolygon(roof1X, roof1Y, 3);
        
        int[] roof2X = {80, 95, 110};
        int[] roof2Y = {20, 5, 20};
        g2d.fillPolygon(roof2X, roof2Y, 3);
        
        // Текст
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        g2d.drawString("BUILDMASTER", 120, 30);
        g2d.drawString("PRO", 120, 45);
        
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        g2d.drawString("СТРОИТЕЛЬСТВО", 120, 60);
        
        g2d.dispose();
        return img;
    }
    
    // Панель для отрисовки
    private static class ConstructionPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g);
            repaint();
        }
    }
} 