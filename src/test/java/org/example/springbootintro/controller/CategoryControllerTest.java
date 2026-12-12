package org.example.springbootintro.controller;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.example.springbootintro.dto.book.BookDtoWithoutCategoryIds;
import org.example.springbootintro.dto.category.CategoryDto;
import org.example.springbootintro.dto.category.CreateCategoryDto;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CategoryControllerTest {

    private record CategoryPage(List<CategoryDto> content) {
    }

    private record BookPage(List<BookDtoWithoutCategoryIds> content) {
    }

    protected static MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void beforeAll(@Autowired WebApplicationContext webApplicationContext) {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("create new category with valid input return categoryDto")
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void createCategory_WithValidParams_ReturnCategoryDto() throws Exception {

        CreateCategoryDto createCategoryDto = new CreateCategoryDto();
        createCategoryDto.setName("History");
        createCategoryDto.setDescription("historical");

        CategoryDto expected = new CategoryDto();
        expected.setName("History");
        expected.setDescription("historical");

        String jsonString = objectMapper.writeValueAsString(createCategoryDto);

        MvcResult mvcResult = mockMvc.perform(
                post("/categories")
                        .content(jsonString)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isCreated())
                .andReturn();

        CategoryDto actual = objectMapper
                .readValue(mvcResult.getResponse().getContentAsString(), CategoryDto.class);

        assertNotNull(actual);
        assertNotNull(actual.getId());

        assertTrue(EqualsBuilder.reflectionEquals(expected, actual, "id"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("create new category with blank name returns bad request")
    public void createCategory_WithBlankName_ReturnBadRequest() throws Exception {

        CreateCategoryDto createCategoryDto = new CreateCategoryDto();
        createCategoryDto.setName("");
        createCategoryDto.setDescription("historical");

        String jsonString = objectMapper.writeValueAsString(createCategoryDto);

        mockMvc.perform(
                post("/categories")
                        .content(jsonString)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isBadRequest());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("create new category with role USER returns forbidden")
    public void createCategory_WithUserRole_ReturnForbidden() throws Exception {

        CreateCategoryDto createCategoryDto = new CreateCategoryDto();
        createCategoryDto.setName("History");
        createCategoryDto.setDescription("historical");

        String jsonString = objectMapper.writeValueAsString(createCategoryDto);

        mockMvc.perform(
                post("/categories")
                        .content(jsonString)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isForbidden());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get all categories returns page sorted by name")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void getAll_CategoriesExist_ReturnPageOfCategoriesSortedByName() throws Exception {

        List<String> expected = List.of("Fiction", "History", "Science");

        MvcResult mvcResult = mockMvc.perform(
                get("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        CategoryPage page = objectMapper
                .readValue(mvcResult.getResponse().getContentAsString(), CategoryPage.class);

        List<String> actual = page.content().stream()
                .map(categoryDto -> categoryDto.getName())
                .toList();

        assertEquals(expected, actual);
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get category by existing id returns categoryDto")
    @Sql(scripts = "classpath:database/categories/add-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void getCategoryById_CategoryExists_ReturnCategoryDto() throws Exception {

        Long categoryId = 3L;

        CategoryDto expected = new CategoryDto();
        expected.setId(categoryId);
        expected.setName("Science");
        expected.setDescription("Science books");

        MvcResult mvcResult = mockMvc.perform(
                get("/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        CategoryDto actual = objectMapper
                .readValue(mvcResult.getResponse().getContentAsString(), CategoryDto.class);

        assertNotNull(actual);
        assertTrue(EqualsBuilder.reflectionEquals(expected, actual));
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get category by non-existing id returns not found")
    public void getCategoryById_CategoryNotExist_ReturnNotFound() throws Exception {

        Long categoryId = 100L;

        mockMvc.perform(
                get("/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("update existing category with valid input returns updated categoryDto")
    @Sql(scripts = "classpath:database/categories/add-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void updateCategory_WithValidParams_ReturnUpdatedCategoryDto() throws Exception {

        Long categoryId = 3L;

        CreateCategoryDto updateCategoryDto = new CreateCategoryDto();
        updateCategoryDto.setName("UpdatedName");
        updateCategoryDto.setDescription("updated description");

        CategoryDto expected = new CategoryDto();
        expected.setId(categoryId);
        expected.setName("UpdatedName");
        expected.setDescription("updated description");

        String jsonString = objectMapper.writeValueAsString(updateCategoryDto);

        MvcResult mvcResult = mockMvc.perform(
                put("/categories/{id}", categoryId)
                        .content(jsonString)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        CategoryDto actual = objectMapper
                .readValue(mvcResult.getResponse().getContentAsString(), CategoryDto.class);

        assertNotNull(actual);
        assertTrue(EqualsBuilder.reflectionEquals(expected, actual));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("delete existing category returns no content and category is no longer available")
    @Sql(scripts = "classpath:database/categories/add-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void deleteCategory_CategoryExists_ReturnNoContent() throws Exception {

        Long categoryId = 3L;

        mockMvc.perform(
                delete("/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNoContent());

        mockMvc.perform(
                get("/categories/{id}", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get books by category id returns only books of this category sorted by title")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void getBooksByCategoryId_CategoryHasBooks_ReturnPageOfBooks() throws Exception {

        Long categoryId = 1L;

        List<String> expected = List.of("History of Ukraine", "World History");

        MvcResult mvcResult = mockMvc.perform(
                get("/categories/{id}/books", categoryId)
                        .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        BookPage page = objectMapper
                .readValue(mvcResult.getResponse().getContentAsString(), BookPage.class);

        List<String> actual = page.content().stream()
                .map(bookDtoWithoutCategoryIds -> bookDtoWithoutCategoryIds.getTitle())
                .toList();

        assertEquals(expected, actual);
    }
}
