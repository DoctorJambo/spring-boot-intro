package org.example.springbootintro.controller;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.example.springbootintro.dto.book.BookDto;
import org.example.springbootintro.dto.book.BookSearchParametersDto;
import org.example.springbootintro.dto.book.CreateBookRequestDto;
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
import java.math.BigDecimal;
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
class BookControllerTest {

    private record BookPage(List<BookDto> content) {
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
    @DisplayName("create new book with valid input data")
    @Sql(scripts = "classpath:database/categories/add-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void createBook_WitchValidRequestDto_ReturnBookDto() throws Exception {

        CreateBookRequestDto createBookRequestDto = new CreateBookRequestDto();
        createBookRequestDto.setTitle("NewTitle");
        createBookRequestDto.setAuthor("NewBob");
        createBookRequestDto.setIsbn("654321");
        createBookRequestDto.setPrice(BigDecimal.valueOf(38));
        createBookRequestDto.setCategoryIds(List.of(3L));

        BookDto expected = new BookDto();
        expected.setTitle("NewTitle");
        expected.setAuthor("NewBob");
        expected.setIsbn("654321");
        expected.setPrice(BigDecimal.valueOf(38));
        expected.setCategoryIds(List.of(3L));

        String jsonString = objectMapper.writeValueAsString(createBookRequestDto);

        MvcResult result = mockMvc
                .perform(
                        post("/books")
                                .content(jsonString)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isCreated())
                .andReturn();

        BookDto actual = objectMapper
                .readValue(result.getResponse().getContentAsString(), BookDto.class);

        System.out.println("EXPECTED=" + objectMapper.writeValueAsString(expected));
        System.out.println("ACTUAL=" + objectMapper.writeValueAsString(actual));

        assertNotNull(actual);
        assertNotNull(actual.getId());
        assertTrue(EqualsBuilder.reflectionEquals(expected, actual, "id"));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("create new book with invalid input data returns bad request")
    public void createBook_WithInvalidRequestDto_ReturnBadRequest() throws Exception {

        CreateBookRequestDto createBookRequestDto = new CreateBookRequestDto();
        createBookRequestDto.setTitle("");
        createBookRequestDto.setAuthor("NewBob");
        createBookRequestDto.setIsbn("1");
        createBookRequestDto.setPrice(BigDecimal.valueOf(-1));
        createBookRequestDto.setCategoryIds(List.of());

        String jsonString = objectMapper.writeValueAsString(createBookRequestDto);

        mockMvc
                .perform(
                        post("/books")
                                .content(jsonString)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isBadRequest());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("create new book with role USER returns forbidden")
    public void createBook_WithUserRole_ReturnForbidden() throws Exception {

        CreateBookRequestDto createBookRequestDto = new CreateBookRequestDto();
        createBookRequestDto.setTitle("NewTitle");
        createBookRequestDto.setAuthor("NewBob");
        createBookRequestDto.setIsbn("654321");
        createBookRequestDto.setPrice(BigDecimal.valueOf(38));
        createBookRequestDto.setCategoryIds(List.of(3L));

        String jsonString = objectMapper.writeValueAsString(createBookRequestDto);

        mockMvc
                .perform(
                        post("/books")
                                .content(jsonString)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isForbidden());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get all books returns page sorted by author")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void getAll_BooksExist_ReturnPageOfBooksSortedByAuthor() throws Exception {

        List<String> expected = List.of("World History", "Dune", "History of Ukraine");

        MvcResult result = mockMvc
                .perform(
                        get("/books")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        BookPage page = objectMapper
                .readValue(result.getResponse().getContentAsString(), BookPage.class);

        List<String> actual = page.content().stream()
                .map(BookDto::getTitle)
                .toList();

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("get all books without authentication returns unauthorized")
    public void getAll_WithoutAuthentication_ReturnUnauthorized() throws Exception {

        mockMvc
                .perform(
                        get("/books")
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isUnauthorized());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get book by existing id returns bookDto")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void getBookById_BookExists_ReturnBookDto() throws Exception {

        Long bookId = 1L;

        BookDto expected = new BookDto();
        expected.setId(bookId);
        expected.setTitle("History of Ukraine");
        expected.setAuthor("Tobby");
        expected.setIsbn("978-0000000001");
        expected.setPrice(new BigDecimal("45.99"));
        expected.setCategoryIds(List.of(1L));

        MvcResult result = mockMvc
                .perform(
                        get("/books/{id}", bookId)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        BookDto actual = objectMapper
                .readValue(result.getResponse().getContentAsString(), BookDto.class);

        assertNotNull(actual);
        assertTrue(EqualsBuilder.reflectionEquals(expected, actual));
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("get book by non-existing id returns not found")
    public void getBookById_BookNotExist_ReturnNotFound() throws Exception {

        Long bookId = 100L;

        mockMvc.perform(
                        get("/books/{id}", bookId)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("update existing book with valid input data returns updated bookDto")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void updateBookById_WithValidRequestDto_ReturnUpdatedBookDto() throws Exception {

        Long bookId = 1L;

        CreateBookRequestDto updateBookRequestDto = new CreateBookRequestDto();
        updateBookRequestDto.setTitle("UpdatedTitle");
        updateBookRequestDto.setAuthor("UpdatedBob");
        updateBookRequestDto.setIsbn("123456");
        updateBookRequestDto.setPrice(BigDecimal.valueOf(50));
        updateBookRequestDto.setCategoryIds(List.of(2L));

        BookDto expected = new BookDto();
        expected.setId(bookId);
        expected.setTitle("UpdatedTitle");
        expected.setAuthor("UpdatedBob");
        expected.setIsbn("123456");
        expected.setPrice(BigDecimal.valueOf(50));
        expected.setCategoryIds(List.of(2L));

        String jsonString = objectMapper.writeValueAsString(updateBookRequestDto);

        MvcResult result = mockMvc
                .perform(
                        put("/books/{id}", bookId)
                                .content(jsonString)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        BookDto actual = objectMapper
                .readValue(result.getResponse().getContentAsString(), BookDto.class);

        assertNotNull(actual);
        assertTrue(EqualsBuilder.reflectionEquals(expected, actual));
    }

    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @Test
    @DisplayName("delete existing book returns no content and book is no longer available")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void deleteBookById_BookExists_ReturnNoContent() throws Exception {

        Long bookId = 1L;

        mockMvc.perform(
                        delete("/books/{id}", bookId)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNoContent());

        mockMvc.perform(
                        get("/books/{id}", bookId)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound());
    }

    @WithMockUser(username = "user", roles = {"USER"})
    @Test
    @DisplayName("search books by title part returns only matching books")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void search_ByTitlePart_ReturnPageOfMatchingBooks() throws Exception {

        BookSearchParametersDto searchParameters =
                new BookSearchParametersDto("History", null, null);

        List<String> expected = List.of("History of Ukraine", "World History");

        String jsonString = objectMapper.writeValueAsString(searchParameters);

        MvcResult result = mockMvc
                .perform(
                        get("/books/search")
                                .param("sort", "title,asc")
                                .content(jsonString)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andReturn();

        BookPage page = objectMapper
                .readValue(result.getResponse().getContentAsString(), BookPage.class);

        List<String> actual = page.content().stream()
                .map(BookDto::getTitle)
                .toList();

        assertEquals(expected, actual);
    }
}
