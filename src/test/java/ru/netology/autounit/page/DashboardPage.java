package ru.netology.autounit.page;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;

public class DashboardPage {

    private ElementsCollection cards = $$(".list__item div");

    public int getCardBalanceByIndex(int cardIndex) {
        SelenideElement card = cards.get(cardIndex - 1).shouldBe(visible);
        String text = card.getText();
        return extractBalance(text);
    }

    public TransferPage selectCardToTopUpByIndex(int cardIndex) {
        SelenideElement card = cards.get(cardIndex - 1).shouldBe(visible);
        card.$("[data-test-id=action-deposit]").click();
        return new TransferPage();
    }

    private int extractBalance(String text) {
        String balanceStart = "баланс: ";
        String balanceFinish = " р.";
        int start = text.indexOf(balanceStart);
        int finish = text.indexOf(balanceFinish);
        String value = text.substring(start + balanceStart.length(), finish)
                .replaceAll("\\s", "")
                .replace(",", ".")
                .trim();
        return (int) Double.parseDouble(value);
    }
}