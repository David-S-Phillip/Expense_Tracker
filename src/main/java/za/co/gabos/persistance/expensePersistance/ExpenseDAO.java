package za.co.gabos.persistance.expensePersistance;

import za.co.gabos.expense.Expense;

import java.util.List;
import java.util.Optional;

public interface ExpenseDAO {
    /**
     * Create a expense and add it to the database, we return a expense because after persisting to the database we recieve its id value
     * @param expense
     * @return
     */
    Expense create(Expense expense);

    /**
     * Finds a Expense using its id value
     * @param id
     * @return
     */
    Optional<Expense> findById(int id);

    /**
     * Finds all expenses that belongs to a user
     * @param userId
     * @return
     */
    List<Expense> findByUserId(int userId);

    /**
     * Finds all expenses that belong to a specific user and a specific category e.g i want all of Bruvs expenses from the grocery category
     * @param userId
     * @param categoryId
     * @return
     */
    List<Expense> findByUserIdAndCategoryId(int userId, int categoryId);

    /**
     * Delete entry or expense by id
     * @param id
     * @return
     */
    boolean deleteById(int id);
}