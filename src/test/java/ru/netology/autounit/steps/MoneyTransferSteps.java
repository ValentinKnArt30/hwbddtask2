package ru.netology.autounit.steps;

import io.cucumber.java.ru.Дано;
import io.cucumber.java.ru.Когда;
import io.cucumber.java.ru.Тогда;
import ru.netology.autounit.data.DataHelper;
import ru.netology.autounit.page.DashboardPage;
import ru.netology.autounit.page.LoginPage;
import ru.netology.autounit.page.TransferPage;
import ru.netology.autounit.page.VerificationPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.Assert.assertEquals;

public class MoneyTransferSteps {

    private DashboardPage dashboard;
    private DataHelper.AuthInfo authInfo;

    @Дано("пользователь залогинен с именем {string} и паролем {string}")
    public void login(String username, String password) {
        open("http://localhost:9999");
        authInfo = new DataHelper.AuthInfo(username, password);
        LoginPage loginPage = new LoginPage();
        VerificationPage verificationPage = loginPage.validLogin(authInfo);
        dashboard = verificationPage.validVerify(DataHelper.getVerificationCodeFor(authInfo));
    }

    @Когда("пользователь переводит {int} рублей с карты с номером {string} на свою {int} карту с главной страницы")
    public void transferMoney(int amount, String fromCardNumber, int toCardIndex) {
        DataHelper.CardInfo fromCard = null;
        for (int i = 0; i < 2; i++) {
            DataHelper.CardInfo card = (i == 0)
                    ? DataHelper.getFirstCard()
                    : DataHelper.getSecondCard();
            if (card.getNumber().equals(fromCardNumber)) {
                fromCard = card;
                break;
            }
        }
        if (fromCard == null) throw new RuntimeException("Неизвестная карта отправителя: " + fromCardNumber);

        TransferPage transferPage = dashboard.selectCardToTopUpByIndex(toCardIndex);
        transferPage.validTransfer(fromCard, amount);
    }

    @Тогда("баланс его {int} карты из списка на главной странице должен стать {int} рублей")
    public void verifyCardBalance(int cardIndex, int expectedBalance) {
        int actualBalance = dashboard.getCardBalanceByIndex(cardIndex);
        assertEquals(expectedBalance, actualBalance);
    }
}